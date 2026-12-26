package com.builtbroken.mc.testing.junit.testers;

import com.builtbroken.mc.testing.junit.TestManager;
import java.util.Deque;
import java.util.LinkedList;
import java.util.Queue;
import javax.annotation.Nullable;
import lombok.NoArgsConstructor;
import net.minecraft.command.ICommandSource;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.world.World;

/**
 * Dummy version of {@link ICommandSource} that can be used for tests.
 *
 * <p>
 * It behaves like a console that is allowed to run every command: it reports
 * permission level checks as passed, receives feedback and errors, and stores
 * every message sent to it in {@link #messages} instead of printing it. Set
 * {@link #world}, {@link #server} and {@link #position} (or use
 * {@link #DummyCommandSender(TestManager)}) before executing commands that need
 * them.
 */
@NoArgsConstructor
public class DummyCommandSender implements ICommandSource
{
	/** World returned by {@link #getEntityWorld()}; {@code null} until assigned. */
	public World world;
	/** Server returned by {@link #getServer()}; {@code null} until assigned. */
	public MinecraftServer server;
	/** Position reported by {@link #getPosition()}, defaults to 0, 0, 0. */
	public Vec3d position = Vec3d.ZERO;

	private final Deque<ITextComponent> messageQueue = new LinkedList<>();
	/**
	 * Messages received through {@link #sendMessage(ITextComponent)}, oldest first.
	 * This is a view of the queue used by {@link #pollLastMessage()}.
	 */
	public final Queue<ITextComponent> messages = messageQueue;

	/**
	 * Creates a sender bound to the manager's server and its default world (id 0).
	 *
	 * @param testManager
	 *            the manager providing the server and world; the world is created
	 *            if it does not exist yet
	 */
	public DummyCommandSender(TestManager testManager)
	{
		world = testManager.getWorld();
		server = testManager.getServer();
	}

	/**
	 * Gets the name of this sender.
	 *
	 * @return always {@code "dummy"}
	 */
	public String getName()
	{
		return "dummy";
	}

	/**
	 * Permission check that always succeeds.
	 *
	 * @param permLevel
	 *            ignored
	 * @param commandName
	 *            ignored
	 * @return always {@code true}
	 */
	public boolean canUseCommand(int permLevel, String commandName)
	{
		return true;
	}

	/**
	 * Gets the world commands run in.
	 *
	 * @return {@link #world}
	 */
	public World getEntityWorld()
	{
		return world;
	}

	/**
	 * Gets the server commands run on.
	 *
	 * @return {@link #server}, or {@code null} if it was not assigned
	 */
	@Nullable
	public MinecraftServer getServer()
	{
		return server;
	}

	@Override
	public void sendMessage(ITextComponent component)
	{
		messageQueue.offer(component);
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
	 * Gets the block position of the sender.
	 *
	 * @return {@link #position} converted to a block position
	 */
	public BlockPos getPosition()
	{
		return new BlockPos(position);
	}

	/**
	 * Gets the exact position of the sender.
	 *
	 * @return {@link #position}
	 */
	public Vec3d getPositionVector()
	{
		return position;
	}

	@Override
	public boolean shouldReceiveFeedback()
	{
		return true;
	}

	@Override
	public boolean shouldReceiveErrors()
	{
		return true;
	}

	@Override
	public boolean allowLogging()
	{
		return false;
	}
}
