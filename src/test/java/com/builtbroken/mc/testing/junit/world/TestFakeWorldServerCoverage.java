package com.builtbroken.mc.testing.junit.world;

import com.builtbroken.mc.testing.junit.server.FakeDedicatedServer;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.registry.Bootstrap;
import net.minecraft.world.chunk.ChunkStatus;
import net.minecraft.world.chunk.listener.IChunkStatusListener;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class TestFakeWorldServerCoverage
{
    @Test
    public void testWorldConvenienceFactoriesAndChunkStatusListener()
    {
        Bootstrap.register();
        FakeWorldServer unnamedWorld = FakeWorldServer.newWorld();
        FakeWorldServer namedWorld = FakeWorldServer.newWorld("named-world-factory");
        try
        {
            Assertions.assertNotNull(unnamedWorld);
            Assertions.assertNotNull(namedWorld);
            Assertions.assertNotSame(unnamedWorld.getServer(), namedWorld.getServer());

            IChunkStatusListener listener = FakeWorldServer.createStatusListener();
            listener.start(new ChunkPos(0, 0));
            listener.statusChanged(new ChunkPos(0, 0), ChunkStatus.FULL);
            listener.stop();
        }
        finally
        {
            ((FakeDedicatedServer) unnamedWorld.getServer()).dispose();
            ((FakeDedicatedServer) namedWorld.getServer()).dispose();
        }
    }

    @Test
    public void testServerFactoryRejectsFailedInitialization()
    {
        Bootstrap.register();
        Assertions.assertThrows(IllegalStateException.class, () -> FakeWorldServer.createServer("failed-world-factory",
                file -> new FakeDedicatedServer(file)
                {
                    @Override
                    public boolean init()
                    {
                        return false;
                    }
                }));
    }
}