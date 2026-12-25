package com.builtbroken.mc.testing.junit.helpers;

import com.builtbroken.mc.testing.junit.TestManager;
import com.builtbroken.mc.testing.junit.world.FakeWorldServer;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

class TestWorldTestHelper
{
	private static final int EXPECTED_TICK_COUNT = 3;
	private static final TestManager TEST_MANAGER = new TestManager("world_test_helper", Assertions::fail);
	private FakeWorldServer world;

	@BeforeEach
	void beforeEachTest()
	{
		world = TEST_MANAGER.getWorld();
	}

	@AfterEach
	void afterEachTest()
	{
		TEST_MANAGER.cleanupBetweenTests();
	}

	@AfterAll
	static void afterAllTests()
	{
		TEST_MANAGER.tearDownTest();
	}

	@Test
	void fillsInclusiveBlockVolumeBetweenCorners()
	{
		BlockState blockState = Blocks.GRASS_BLOCK.getDefaultState();
		BlockPos firstCorner = new BlockPos(1, 2, 3);
		BlockPos secondCorner = new BlockPos(-1, 0, 1);

		WorldTestHelper.fillBlockVolume(world, blockState, firstCorner, secondCorner);

		for (int x = -1; x <= 1; x++)
		{
			for (int y = 0; y <= 2; y++)
			{
				for (int z = 1; z <= 3; z++)
				{
					Assertions.assertSame(blockState, world.getBlockState(new BlockPos(x, y, z)));
				}
			}
		}
		Assertions.assertNotSame(blockState, world.getBlockState(new BlockPos(2, 2, 3)));
	}

	@Test
	void assertsBlockStateAfterTickActions()
	{
		BlockPos pos = new BlockPos(1, 2, 3);
		BlockState expectedState = Blocks.STONE.getDefaultState();
		Runnable tickAction = Mockito.mock(Runnable.class);
		Mockito.doAnswer(invocation ->
		{
			world.setBlockState(pos, expectedState, 3);
			return null;
		}).when(tickAction).run();

		BlockState actualState = WorldTestHelper.assertBlockStateAfterTicks(world, pos, expectedState,
				EXPECTED_TICK_COUNT, tickAction);

		Mockito.verify(tickAction, Mockito.times(EXPECTED_TICK_COUNT)).run();
		Assertions.assertSame(expectedState, actualState);
	}

	@Test
	void failsWhenBlockStateDoesNotMatch()
	{
		Assertions.assertThrows(AssertionError.class, () -> WorldTestHelper.assertBlockStateAfterTicks(world,
				BlockPos.ZERO, Blocks.STONE.getDefaultState(), 0, () ->
				{
					Assertions.fail("No tick action should run when tick count is zero.");
				}));
	}

	@Test
	void rejectsNegativeTickCount()
	{
		Assertions.assertThrows(IllegalArgumentException.class, () -> WorldTestHelper.assertBlockStateAfterTicks(world,
				BlockPos.ZERO, Blocks.AIR.getDefaultState(), -1, () ->
				{
				}));
	}
}
