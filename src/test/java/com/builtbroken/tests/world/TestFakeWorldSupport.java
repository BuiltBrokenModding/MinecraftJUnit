package com.builtbroken.tests.world;

import com.builtbroken.mc.testing.junit.server.FakeDedicatedServer;
import com.builtbroken.mc.testing.junit.world.ChunkProviderEmpty;
import com.builtbroken.mc.testing.junit.world.ChunkProviderServer;
import com.builtbroken.mc.testing.junit.world.FakeChunk;
import com.builtbroken.mc.testing.junit.world.FakeChunkLoader;
import com.builtbroken.mc.testing.junit.world.FakeWorld;
import com.builtbroken.mc.testing.junit.world.FakeWorldSaveHandler;
import com.builtbroken.mc.testing.junit.world.FakeWorldServer;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.fluid.Fluids;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.tileentity.ChestTileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.registry.Bootstrap;
import net.minecraft.world.NextTickListEntry;
import net.minecraft.world.TickPriority;
import net.minecraft.world.chunk.ChunkPrimer;
import net.minecraft.world.chunk.ChunkStatus;
import net.minecraft.world.storage.WorldInfo;
import net.minecraft.world.GameType;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.WorldType;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.util.Collections;
import java.util.concurrent.atomic.AtomicInteger;

public class TestFakeWorldSupport
{
    @Test
    public void testFakeWorldNoOpMethodsAndEmptyTickLists()
    {
        Bootstrap.register();
        FakeWorld world = FakeWorld.newWorld("support-world");
        BlockPos pos = new BlockPos(1, 2, 3);

        Assertions.assertFalse(world.addEntity(null));
        world.debugInfo = false;
        world.setBlockState(pos, Blocks.AIR.getDefaultState(), 3);
        world.debugInfo = true;
        Assertions.assertNull(world.getMapData("map"));
        world.registerMapData(null);
        Assertions.assertEquals(0, world.getNextMapId());
        world.sendBlockBreakProgress(0, pos, 0);
        world.playMovingSound(null, null, null, null, 0, 0);
        world.playSound(null, 0, 0, 0, null, null, 0, 0);
        world.notifyBlockUpdate(pos, Blocks.AIR.getDefaultState(), Blocks.AIR.getDefaultState(), 0);
        world.playEvent(null, 0, pos, 0);
        Assertions.assertTrue(world.getPlayers().isEmpty());

        Assertions.assertFalse(world.getPendingBlockTicks().isTickScheduled(pos, Blocks.AIR));
        Assertions.assertFalse(world.getPendingBlockTicks().isTickPending(pos, Blocks.AIR));
        world.getPendingBlockTicks().scheduleTick(pos, Blocks.AIR, 0, TickPriority.NORMAL);
        world.getPendingBlockTicks().addAll(Collections.<NextTickListEntry<Block>>emptyList().stream());

        Assertions.assertFalse(world.getPendingFluidTicks().isTickScheduled(pos, Fluids.WATER));
        Assertions.assertFalse(world.getPendingFluidTicks().isTickPending(pos, Fluids.WATER));
        world.getPendingFluidTicks().scheduleTick(pos, Fluids.WATER, 0, TickPriority.NORMAL);
        world.getPendingFluidTicks().addAll(Collections.<NextTickListEntry<net.minecraft.fluid.Fluid>>emptyList().stream());
    }

    @Test
    public void testFakeChunksAndChunkLoaders()
    {
        Bootstrap.register();
        FakeWorld world = FakeWorld.newWorld("chunk-support-world");
        FakeChunk chunk = new FakeChunk(world, 1, 2);
        FakeChunk primerChunk = new FakeChunk(world, new ChunkPrimer(new ChunkPos(3, 4), null));
        BlockPos pos = new BlockPos(1, 2, 3);

        world.debugInfo = false;
        chunk.removeTileEntity(pos);
        world.debugInfo = true;
        chunk.removeTileEntity(pos);
        chunk.setLoaded(true);
        chunk.removeTileEntity(pos);
        ChestTileEntity tile = new ChestTileEntity();
        chunk.getTileEntityMap().put(pos, tile);
        chunk.removeTileEntity(pos);
        Assertions.assertFalse(chunk.getTileEntityMap().containsKey(pos));

        FakeChunkLoader loader = new FakeChunkLoader();
        Assertions.assertTrue(loader.loadChunk(world, 3, 4) instanceof FakeChunk);
        loader.saveChunk(world, chunk);
        loader.saveExtraChunkData(world, chunk);
        loader.chunkTick();
        loader.flush();
        Assertions.assertFalse(loader.isChunkGeneratedAt(3, 4));
        Assertions.assertNotNull(primerChunk);
    }

    @Test
    public void testChunkProvidersExposeTheirFakeWorldState()
    {
        Bootstrap.register();
        FakeWorld world = FakeWorld.newWorld("chunk-provider-world");
        ChunkProviderServer provider = (ChunkProviderServer) world.getChunkProvider();

        Assertions.assertSame(world, provider.getWorld());
        Assertions.assertNotNull(provider.getChunkGenerator());
        Assertions.assertNotNull(provider.func_212863_j_());
        Assertions.assertNull(provider.getChunk(4, 5, ChunkStatus.FULL, false));
        Assertions.assertTrue(provider.makeString().endsWith("0"));
        Assertions.assertTrue(provider.getChunk(4, 5, ChunkStatus.FULL, true) instanceof FakeChunk);
        Assertions.assertSame(provider.getChunk(4, 5, ChunkStatus.FULL, true),
                provider.getChunk(4, 5, ChunkStatus.FULL, true));
        provider.tick(() -> true);

        ChunkProviderEmpty emptyProvider = new ChunkProviderEmpty(world, provider.getChunkGenerator());
        Assertions.assertSame(world, emptyProvider.getWorld());
    }

    @Test
    public void testFakeWorldSaveHandlerAndServerWorldCallbacks() throws Exception
    {
        Bootstrap.register();
        WorldSettings settings = new WorldSettings(0, GameType.SURVIVAL, false, false, WorldType.FLAT);
        WorldInfo info = new WorldInfo(settings, "save-handler-world");
        FakeWorldSaveHandler simpleHandler = new FakeWorldSaveHandler(info);
        FakeWorldSaveHandler handler = new FakeWorldSaveHandler(new File("out/test/save-handler"), "world", null, info);

        Assertions.assertSame(info, simpleHandler.loadWorldInfo());
        Assertions.assertSame(info, handler.loadWorldInfo());
        simpleHandler.checkSessionLock();
        simpleHandler.saveWorldInfo(info);
        simpleHandler.saveWorldInfoWithPlayer(info, new CompoundNBT());

        FakeDedicatedServer server = new FakeDedicatedServer(new File("out/test/world-support-server"));
        try
        {
            Assertions.assertTrue(server.init());
            FakeWorldServer world = FakeWorldServer.newWorld(server, 0, "world-support");
            AtomicInteger callbackCount = new AtomicInteger();
            world.setBlockState(new BlockPos(0, 80, 0), Blocks.AIR.getDefaultState(), 3);
            world.setBlockCallback = (pos, state) -> callbackCount.incrementAndGet();
            world.setBlockState(new BlockPos(0, 80, 0), Blocks.AIR.getDefaultState(), 3);
            Assertions.assertEquals(1, callbackCount.get());
            Assertions.assertThrows(IllegalArgumentException.class,
                    () -> FakeWorldServer.newWorld(server, 12345, "unregistered-dimension"));

            FakeChunk nonFakeWorldChunk = new FakeChunk(world, 0, 0);
            nonFakeWorldChunk.setLoaded(true);
            nonFakeWorldChunk.removeTileEntity(new BlockPos(1, 1, 1));
        }
        finally
        {
            server.dispose();
        }
    }
}