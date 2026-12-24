package com.builtbroken.mc.testing.junit.testers;

import lombok.NoArgsConstructor;

import com.builtbroken.mc.testing.junit.TestManager;
import net.minecraft.command.ICommandSource;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.Deque;
import java.util.LinkedList;
import java.util.Queue;

/** Dummy version of {@link ICommandSource} that can be used for tests
 *
 * Created by Dark(DarkGuardsman, Robert) on 1/2/20.
 */
@NoArgsConstructor
public class DummyCommandSender implements ICommandSource
{
    public World world;
    public MinecraftServer server;
    public Vec3d position = Vec3d.ZERO;

    private final Deque<ITextComponent> messageQueue = new LinkedList<>();
    public final Queue<ITextComponent> messages = messageQueue;

    public DummyCommandSender(TestManager testManager)
    {
        world = testManager.getWorld();
        server = testManager.getServer();
    }

    public String getName()
    {
        return "dummy";
    }

    public boolean canUseCommand(int permLevel, String commandName)
    {
        return true;
    }

    public World getEntityWorld()
    {
        return world;
    }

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

    public String pollLastMessage() {
        ITextComponent message = messageQueue.pollLast();
        return message == null ? null : message.getString();
    }

    public BlockPos getPosition()
    {
        return new BlockPos(position);
    }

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
