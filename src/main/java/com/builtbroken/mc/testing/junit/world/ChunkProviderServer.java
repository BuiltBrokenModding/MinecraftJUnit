package com.builtbroken.mc.testing.junit.world;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.World;
import net.minecraft.world.chunk.AbstractChunkProvider;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.ChunkStatus;
import net.minecraft.world.chunk.IChunk;
import net.minecraft.world.gen.ChunkGenerator;
import net.minecraft.world.lighting.WorldLightManager;

import java.util.function.BooleanSupplier;

public class ChunkProviderServer extends AbstractChunkProvider
{
    public final Long2ObjectMap<Chunk> MAP = new Long2ObjectOpenHashMap<>(8192);
    private final ChunkGenerator<?> generator;
    private final World world;
    private final WorldLightManager lightManager;

    public ChunkProviderServer(World world, ChunkGenerator<?> generator)
    {
        this.world = world;
        this.generator = generator;
        this.lightManager = new WorldLightManager(this, true, true);
    }

    @Override
    public IChunk getChunk(int x, int z, ChunkStatus status, boolean nonNull)
    {
        long l = ChunkPos.asLong(x, z);
        Chunk chunk = MAP.get(l);
        if (chunk == null && nonNull)
        {
            chunk = new FakeChunk(world, x, z);
            chunk.setLoaded(true);
            MAP.put(l, chunk);
        }
        return chunk;
    }

    @Override
    public void tick(BooleanSupplier hasTimeLeft) { }

    @Override
    public String makeString() { return "FakeChunkProvider: " + MAP.size(); }

    @Override
    public ChunkGenerator<?> getChunkGenerator() { return generator; }

    @Override
    public WorldLightManager func_212863_j_() { return lightManager; }

    @Override
    public IBlockReader getWorld() { return world; }
}