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
