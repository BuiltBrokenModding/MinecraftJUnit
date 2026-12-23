package com.builtbroken.mc.testing.junit.world;

import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;

public class FakeChunkLoader {
    public Chunk loadChunk(World worldIn, int x, int z) {
        return new FakeChunk(worldIn, x, z);
    }

    public void saveChunk(World worldIn, Chunk chunkIn) {

    }

    public void saveExtraChunkData(World worldIn, Chunk chunkIn) {

    }

    public void chunkTick() {

    }

    public void flush() {

    }

    public boolean isChunkGeneratedAt(int x, int z) {
        return false;
    }
}
