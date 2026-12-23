package com.builtbroken.mc.testing.junit.world;

import net.minecraft.world.World;
import net.minecraft.world.gen.ChunkGenerator;

public class ChunkProviderEmpty extends ChunkProviderServer
{
    public ChunkProviderEmpty(World world, ChunkGenerator<?> generator)
    {
        super(world, generator);
    }
}