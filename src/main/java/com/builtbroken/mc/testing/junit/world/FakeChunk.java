package com.builtbroken.mc.testing.junit.world;

import java.util.Arrays;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.Biomes;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.ChunkPrimer;

/** Created by Cow Pi on 8/24/2015. */
public class FakeChunk extends Chunk
{
	public FakeChunk(World world, int chunkX, int chunkZ)
	{
		super(world, new ChunkPos(chunkX, chunkZ), createBiomes());
	}

	public FakeChunk(World world, ChunkPrimer primer)
	{
		super(world, primer);
	}

	@Override
	@SuppressWarnings("PMD.GuardLogStatement")
	public void removeTileEntity(BlockPos pos)
	{
		if (isDebugLoggingEnabled())
		{
			debug("removeTileEntity(" + pos + ")");
		}

		if (this.loaded)
		{
			TileEntity tileentity = this.getTileEntityMap().remove(pos);
			if (isDebugLoggingEnabled())
			{
				debug(" removed tile = " + tileentity);
			}
			if (tileentity != null)
			{
				tileentity.remove();
			}
		}
	}

	private static Biome[] createBiomes()
	{
		Biome[] biomes = new Biome[256];
		Arrays.fill(biomes, Biomes.PLAINS);
		return biomes;
	}

	protected void debug(String msg)
	{
		if (isDebugLoggingEnabled())
		{
			((AbstractFakeWorld) getWorld()).logger.info(this + " " + msg);
		}
	}

	private boolean isDebugLoggingEnabled()
	{
		return getWorld() instanceof AbstractFakeWorld && ((AbstractFakeWorld) getWorld()).debugInfo
				&& ((AbstractFakeWorld) getWorld()).logger.isInfoEnabled();
	}
}
