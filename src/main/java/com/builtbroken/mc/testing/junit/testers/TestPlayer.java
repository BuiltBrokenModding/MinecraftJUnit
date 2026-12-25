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
 * Version of the player designed for JUnit testing. Needs a server instance,
 * server world, and profile data to be created.
 */
@SuppressWarnings("PMD.TestClassWithoutTestCases")
public class TestPlayer extends ServerPlayerEntity
{

	private static GameProfile PROFILE_DEFAULT = new GameProfile(
			UUID.fromString("41C82C87-7AfB-4024-BA57-13D2C99CAE76"), "[UNIT_TESTER]");

	public final Queue<ImmutablePair<Stat<?>, Integer>> statsReceived = new LinkedList();
	private final Deque<ITextComponent> messageQueue = new LinkedList<>();
	public final Queue<ITextComponent> messages = messageQueue;

	/**
	 * Only constructor for this class
	 *
	 * @param server
	 *            - valid server instance, you should only create one for all of
	 *            your tests
	 * @param world
	 *            - server world, needs its own dimID and needs to be registered
	 * @param profile
	 *            = profile data, UUID is not required but name is required
	 */
	public TestPlayer(MinecraftServer server, ServerWorld world, GameProfile profile)
	{
		super(server, world, profile != null ? profile : PROFILE_DEFAULT, new PlayerInteractionManager(world));
	}

	@Deprecated
	public TestPlayer(MinecraftServer server, ServerWorld world)
	{
		super(server, world, PROFILE_DEFAULT, new PlayerInteractionManager(world));
	}

	@Override
	public void addStat(Stat<?> par1StatBase, int par2)
	{
		statsReceived.offer(new ImmutablePair(par1StatBase, par2));
	}

	public void openGui(Object mod, int modGuiId, World world, int x, int y, int z)
	{
	}

	@Override
	public void sendMessage(ITextComponent component)
	{
		this.messageQueue.offer(component);
	}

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
	 * Set location to 0x 0y 0z 0yaw 0 pitch Clears inventory Clears armor Set
	 * current item to 0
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
