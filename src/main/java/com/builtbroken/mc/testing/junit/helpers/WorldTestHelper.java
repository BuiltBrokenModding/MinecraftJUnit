package com.builtbroken.mc.testing.junit.helpers;

import java.util.Objects;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** Utilities for checking world state after explicit test ticks. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class WorldTestHelper
{
	/** Fills every block position in the inclusive volume between two corners. */
	@SuppressWarnings("PMD.DataflowAnomalyAnalysis")
	public static void fillBlockVolume(World world, BlockState blockState, BlockPos firstCorner, BlockPos secondCorner)
	{
		Objects.requireNonNull(world, "world");
		Objects.requireNonNull(blockState, "blockState");
		Objects.requireNonNull(firstCorner, "firstCorner");
		Objects.requireNonNull(secondCorner, "secondCorner");

		int minX = Math.min(firstCorner.getX(), secondCorner.getX());
		int minY = Math.min(firstCorner.getY(), secondCorner.getY());
		int minZ = Math.min(firstCorner.getZ(), secondCorner.getZ());
		int maxX = Math.max(firstCorner.getX(), secondCorner.getX());
		int maxY = Math.max(firstCorner.getY(), secondCorner.getY());
		int maxZ = Math.max(firstCorner.getZ(), secondCorner.getZ());

		for (int x = minX; x <= maxX; x++)
		{
			for (int y = minY; y <= maxY; y++)
			{
				for (int z = minZ; z <= maxZ; z++)
				{
					world.setBlockState(new BlockPos(x, y, z), blockState, 3);
				}
			}
		}
	}

	/**
	 * Runs the supplied tick action the requested number of times, then asserts the
	 * block state.
	 */
	public static BlockState assertBlockStateAfterTicks(World world, BlockPos pos, BlockState expectedState,
			int tickCount, Runnable tickAction)
	{
		Objects.requireNonNull(world, "world");
		Objects.requireNonNull(pos, "pos");
		Objects.requireNonNull(expectedState, "expectedState");
		Objects.requireNonNull(tickAction, "tickAction");
		if (tickCount < 0)
		{
			throw new IllegalArgumentException("Tick count must not be negative: " + tickCount);
		}

		for (int tick = 0; tick < tickCount; tick++)
		{
			tickAction.run();
		}

		BlockState actualState = world.getBlockState(pos);
		if (!expectedState.equals(actualState))
		{
			throw new AssertionError("Expected block state at " + pos + " after " + tickCount + " ticks to be "
					+ expectedState + " but was " + actualState);
		}
		return actualState;
	}
}
