package com.builtbroken.mc.testing.junit.testers;

import com.mojang.authlib.GameProfile;
import java.util.Deque;
import java.util.LinkedList;
import java.util.Queue;
import java.util.UUID;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.management.PlayerInteractionManager;
import net.minecraft.stats.Stat;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.world.GameType;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;
import org.apache.commons.lang3.tuple.ImmutablePair;

/**
 * Version of the player designed for JUnit testing. Needs a server instance and
 * a server world to be created; the profile is optional.
 *
 * <p>
 * Instead of talking to a network connection, the player records what it
 * receives: stat changes are queued in {@link #statsReceived} and chat messages
 * in {@link #messages}. Use {@link #reset()} to return the player to a clean
 * state between tests; {@link com.builtbroken.mc.testing.junit.TestManager}
 * does this for every cached player in
 * {@link com.builtbroken.mc.testing.junit.TestManager#cleanupBetweenTests()}.
 */
@SuppressWarnings("PMD.TestClassWithoutTestCases")
public class TestPlayer extends ServerPlayerEntity
{

	private static GameProfile PROFILE_DEFAULT = new GameProfile(
			UUID.fromString("41C82C87-7AfB-4024-BA57-13D2C99CAE76"), "[UNIT_TESTER]");

	/**
	 * Stat changes passed to {@link #addStat(Stat, int)}, in the order received.
	 * Each entry pairs the stat with the amount it was increased by. Tests may poll
	 * or clear the queue; it is not emptied by {@link #reset()}.
	 */
	public final Queue<ImmutablePair<Stat<?>, Integer>> statsReceived = new LinkedList();
	private final Deque<ITextComponent> messageQueue = new LinkedList<>();
	/**
	 * Chat messages passed to {@link #sendMessage(ITextComponent)}, oldest first.
	 * This is a view of the same queue used by {@link #pollLastMessage()}; it is
	 * not emptied by {@link #reset()}.
	 */
	public final Queue<ITextComponent> messages = messageQueue;

	/**
	 * Creates a test player.
	 *
	 * @param server
	 *            valid server instance, you should only create one for all of your
	 *            tests
	 * @param world
	 *            server world the player belongs to, needs its own dimension and
	 *            needs to be registered with the server
	 * @param profile
	 *            profile data for the player; when {@code null} a default profile
	 *            named {@code [UNIT_TESTER]} is used
	 */
	public TestPlayer(MinecraftServer server, ServerWorld world, GameProfile profile)
	{
		super(server, world, profile != null ? profile : PROFILE_DEFAULT, new PlayerInteractionManager(world));
	}

	/**
	 * Creates a test player with the default {@code [UNIT_TESTER]} profile.
	 *
	 * @param server
	 *            valid server instance
	 * @param world
	 *            server world the player belongs to
	 * @deprecated use
	 *             {@link #TestPlayer(MinecraftServer, ServerWorld, GameProfile)}
	 *             and pass {@code null} for the default profile
	 */
	@Deprecated
	public TestPlayer(MinecraftServer server, ServerWorld world)
	{
		super(server, world, PROFILE_DEFAULT, new PlayerInteractionManager(world));
	}

	/**
	 * Records the stat change in {@link #statsReceived} instead of updating real
	 * statistics.
	 *
	 * @param par1StatBase
	 *            the stat that changed
	 * @param par2
	 *            the amount the stat increased by
	 */
	@Override
	public void addStat(Stat<?> par1StatBase, int par2)
	{
		statsReceived.offer(new ImmutablePair(par1StatBase, par2));
	}

	/**
	 * Legacy GUI hook that intentionally does nothing; no screen or container is
	 * opened for the test player.
	 *
	 * @param mod
	 *            ignored
	 * @param modGuiId
	 *            ignored
	 * @param world
	 *            ignored
	 * @param x
	 *            ignored
	 * @param y
	 *            ignored
	 * @param z
	 *            ignored
	 */
	public void openGui(Object mod, int modGuiId, World world, int x, int y, int z)
	{
	}

	/**
	 * Records the message in {@link #messages} instead of sending it to a client.
	 *
	 * @param component
	 *            the message that was sent to the player
	 */
	@Override
	public void sendMessage(ITextComponent component)
	{
		this.messageQueue.offer(component);
	}

	/**
	 * Removes the <strong>most recently</strong> received message from
	 * {@link #messages} and returns its text.
	 *
	 * @return the plain text of the newest message, or {@code null} if no message
	 *         is queued
	 */
	public String pollLastMessage()
	{
		ITextComponent message = messageQueue.pollLast();
		return message == null ? null : message.getString();
	}

	/**
	 * Uses the item held in the requested hand through its normal right-click
	 * behavior.
	 *
	 * @param hand
	 *            the hand holding the item to use
	 * @return the result of the item's right-click behavior
	 */
	public ActionResult<ItemStack> useItem(Hand hand)
	{
		return getHeldItem(hand).getItem().onItemRightClick(getEntityWorld(), this, hand);
	}

	/**
	 * Changes the game type through the interaction manager without requiring a
	 * connected client, then refreshes abilities and potion state. Switching to
	 * {@link GameType#SPECTATOR} also dismounts the player and drops shoulder
	 * entities.
	 *
	 * @param gameType
	 *            the new game type
	 */
	@Override
	public void setGameType(GameType gameType)
	{
		this.interactionManager.setGameType(gameType);

		if (gameType == GameType.SPECTATOR)
		{
			this.spawnShoulderEntities();
			this.stopRiding();
		} else
		{
			this.setSpectatingEntity(this);
		}

		this.sendPlayerAbilities();
		this.markPotionsDirty();
	}

	/**
	 * Clears the data assigned to the test player.
	 *
	 * <p>
	 * This moves the player to 0, 0, 0 with zero yaw and pitch, clears the armor
	 * and held-item slots and the inventory, selects hotbar slot 0, and sets the
	 * game type to {@link GameType#NOT_SET}. Queued {@link #messages} and
	 * {@link #statsReceived} are not cleared.
	 */
	public void reset()
	{
		this.setLocationAndAngles(0, 0, 0, 0, 0);
		for (EquipmentSlotType slotIn : EquipmentSlotType.values())
		{
			this.setItemStackToSlot(slotIn, ItemStack.EMPTY);
		}
		inventory.clear();
		this.inventory.currentItem = 0;
		setGameType(GameType.NOT_SET);
	}
}
