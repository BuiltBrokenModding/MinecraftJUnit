package com.builtbroken.tests;

import com.builtbroken.mc.testing.junit.TestManager;
import com.builtbroken.mc.testing.junit.testers.TestPlayer;
import com.builtbroken.mc.testing.junit.world.FakeWorldServer;
import com.mojang.authlib.GameProfile;
import net.minecraft.block.Blocks;
import net.minecraft.stats.Stat;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.registry.Bootstrap;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

public class TestManagerPlayers
{
    @Test
    public void testPlayerCacheIncludesWorld()
    {
        Bootstrap.register();
        TestManager manager = new TestManager("player-cache", Assertions::fail);
        try
        {
            GameProfile profile = new GameProfile(UUID.randomUUID(), "world-cache-test");
            TestPlayer overworldPlayer = manager.getPlayer(0, profile);
            TestPlayer endPlayer = manager.getPlayer(1, profile);

            Assertions.assertSame(overworldPlayer, manager.getPlayer(0, profile));
            Assertions.assertNotSame(overworldPlayer, endPlayer);
            Assertions.assertSame(manager.getWorld(0), overworldPlayer.getEntityWorld());
            Assertions.assertSame(manager.getWorld(1), endPlayer.getEntityWorld());
        }
        finally
        {
            manager.tearDownTest();
        }
    }

    @Test
    public void testNullProfileCacheIncludesWorld()
    {
        Bootstrap.register();
        TestManager manager = new TestManager("null-player-cache", Assertions::fail);
        try
        {
            TestPlayer overworldPlayer = manager.getPlayer(0, null);
            TestPlayer endPlayer = manager.getPlayer(1, null);

            Assertions.assertNotSame(overworldPlayer, endPlayer);
        }
        finally
        {
            manager.tearDownTest();
        }
    }

    @Test
    public void testWorldAndPlayerWrappersAreApplied()
    {
        Bootstrap.register();
        TestManager manager = new TestManager("manager-wrappers", Assertions::fail);
        AtomicInteger worldWrapped = new AtomicInteger();
        AtomicInteger playerWrapped = new AtomicInteger();
        manager.withWorldWrapper(world ->
        {
            worldWrapped.incrementAndGet();
            return world;
        }).withPlayerWrapper(player ->
        {
            playerWrapped.incrementAndGet();
            return player;
        });

        try
        {
            FakeWorldServer world = manager.getWorld(0);
            GameProfile profile = new GameProfile(UUID.randomUUID(), "wrapped-player");
            TestPlayer player = manager.getPlayer(0, profile);

            Assertions.assertSame(world, manager.getWorld(0));
            Assertions.assertSame(player, manager.getPlayer(0, profile));
            Assertions.assertEquals(1, worldWrapped.get());
            Assertions.assertEquals(1, playerWrapped.get());
        }
        finally
        {
            manager.tearDownTest();
        }
    }

    @Test
    public void testCenterChunkCleanupAndPlacementGuard()
    {
        Bootstrap.register();
        TestManager manager = new TestManager("manager-cleanup", Assertions::fail);
        try
        {
            FakeWorldServer world = manager.getWorld();
            BlockPos center = new BlockPos(0, 64, 0);
            world.setBlockState(center, Blocks.STONE.getDefaultState(), 3);
            manager.clearCenterChunk();
            Assertions.assertEquals(Blocks.AIR, world.getBlockState(center).getBlock());

            AtomicInteger failures = new AtomicInteger();
            manager.lockToCenterChunk(message -> failures.incrementAndGet());
            world.setBlockCallback.accept(new BlockPos(0, 0, 0), Blocks.AIR.getDefaultState());
            world.setBlockCallback.accept(new BlockPos(-1, 0, 0), Blocks.AIR.getDefaultState());
            world.setBlockCallback.accept(new BlockPos(16, 0, 0), Blocks.AIR.getDefaultState());
            world.setBlockCallback.accept(new BlockPos(0, 0, -1), Blocks.AIR.getDefaultState());
            world.setBlockCallback.accept(new BlockPos(0, 0, 16), Blocks.AIR.getDefaultState());
            world.setBlockCallback.accept(new BlockPos(0, world.getHeight(), 0), Blocks.AIR.getDefaultState());
            world.setBlockCallback.accept(new BlockPos(0, -1, 0), Blocks.AIR.getDefaultState());
            Assertions.assertEquals(6, failures.get());
        }
        finally
        {
            manager.tearDownTest();
        }
    }

    @Test
    @SuppressWarnings("deprecation")
    public void testPlayerLegacyConstructorStatsGuiAndGameTypes()
    {
        Bootstrap.register();
        TestManager manager = new TestManager("player-api-coverage", Assertions::fail);
        try
        {
            TestPlayer player = new TestPlayer(manager.getServer(), manager.getWorld());
            player.addStat((Stat<?>) null, 2);
            Assertions.assertEquals(1, player.statsReceived.size());
            Assertions.assertEquals(2, player.statsReceived.peek().getRight().intValue());
            player.openGui(this, 0, manager.getWorld(), 0, 0, 0);
            player.setGameType(net.minecraft.world.GameType.SPECTATOR);
            player.setGameType(net.minecraft.world.GameType.SURVIVAL);
        }
        finally
        {
            manager.tearDownTest();
        }
    }
}