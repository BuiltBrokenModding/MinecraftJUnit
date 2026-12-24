package com.builtbroken.mc.testing.junit.world;

import com.builtbroken.mc.testing.junit.server.FakeDedicatedServer;
import net.minecraft.block.BlockState;
import net.minecraft.profiler.Profiler;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.GameType;
import net.minecraft.world.dimension.DimensionType;
import net.minecraft.world.server.ServerWorld;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.WorldType;
import net.minecraft.world.chunk.ChunkStatus;
import net.minecraft.world.chunk.listener.IChunkStatusListener;
import net.minecraft.world.storage.WorldInfo;

import java.io.File;
import java.util.function.Function;
import java.util.function.BiConsumer;

/**
 * Version of WorldServer for unit testing
 * Created by Dark on 9/3/2015.
 */
public class FakeWorldServer extends ServerWorld
{

    public static File baseFolder = new File(new File("."), "out/test/FakeWorldWithServer/");
    public BiConsumer<BlockPos, BlockState> setBlockCallback;

    public FakeWorldServer(WorldInfo info, MinecraftServer server, File file, FakeWorldSaveHandler handler, int dimID, WorldSettings settings)
    {
        super(server, Runnable::run, handler, info, getDimensionType(dimID), new Profiler(0L, () -> 0), createStatusListener());
    }

    public static FakeDedicatedServer createServer(String name)
    {
        return createServer(name, FakeDedicatedServer::new);
    }

    static FakeDedicatedServer createServer(String name, Function<File, FakeDedicatedServer> serverFactory)
    {
        FakeDedicatedServer server = serverFactory.apply(new File(baseFolder, name));
        if (!server.init())
        {
            throw new IllegalStateException("Failed to initialize fake server " + name);
        }
        return server;
    }

    static IChunkStatusListener createStatusListener()
    {
        return new IChunkStatusListener()
        {
            @Override
            public void start(net.minecraft.util.math.ChunkPos chunkPos) { }

            @Override
            public void statusChanged(net.minecraft.util.math.ChunkPos chunkPos, ChunkStatus status) { }

            @Override
            public void stop() { }
        };
    }

    public static FakeWorldServer newWorld()
    {
        return newWorld(createServer("TestServer"), 0, "OVERWORLD");
    }

    public static FakeWorldServer newWorld(String name)
    {
        return newWorld(createServer(name), 0, name);
    }

    public static FakeWorldServer newWorld(MinecraftServer server, int dim, String name)
    {
        WorldSettings settings = new WorldSettings(0, GameType.SURVIVAL, false, false, WorldType.FLAT);
        WorldInfo worldInfo = new WorldInfo(settings, name);
        FakeWorldSaveHandler handler = new FakeWorldSaveHandler(baseFolder, name, server, worldInfo);

        //Create world
        FakeWorldServer world = new FakeWorldServer(worldInfo, server, new File(baseFolder, name), handler, dim, settings);
        server.forgeGetWorldMap().put(world.dimension.getType(), world);
        server.markWorldsDirty();

        //Return
        return world;
    }

    private static DimensionType getDimensionType(int id)
    {
        DimensionType dimensionType = DimensionType.getById(id);
        if (dimensionType == null)
        {
            throw new IllegalArgumentException("No dimension type registered for id " + id);
        }
        return dimensionType;
    }

    @Override
    public boolean setBlockState(BlockPos pos, BlockState newState, int flags)
    {
        if (setBlockCallback != null)
        {
            setBlockCallback.accept(pos, newState);
        }
        return super.setBlockState(pos, newState, flags);
    }

}
