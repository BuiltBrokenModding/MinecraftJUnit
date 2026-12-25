package com.builtbroken.tests.example;

import com.builtbroken.mc.testing.junit.TestManager;
import com.builtbroken.mc.testing.junit.helpers.EntityBrainTestHelper;
import com.builtbroken.mc.testing.junit.helpers.EntityTestHelper;
import com.builtbroken.mc.testing.junit.helpers.WorldTestHelper;
import com.builtbroken.mc.testing.junit.world.FakeWorldServer;
import java.util.List;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.WaterAvoidingRandomWalkingGoal;
import net.minecraft.entity.passive.SheepEntity;
import net.minecraft.util.math.BlockPos;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class TestSheepWandering
{
	private static final int GRASS_PAD_MIN = -12;
	private static final int GRASS_PAD_MAX = 12;
	private static final int GRASS_PAD_Y = 63;
	private static final int TICK_COUNT = 200;
	private static final double SHEEP_START_X = 0.5D;
	private static final double SHEEP_START_Y = GRASS_PAD_Y + 1;
	private static final double SHEEP_START_Z = 0.5D;
	private static final double MOVEMENT_THRESHOLD_SQUARED = 0.01D;
	private static final TestManager TEST_MANAGER = new TestManager("sheep_wandering", Assertions::fail);

	@AfterEach
	void afterEachTest()
	{
		TEST_MANAGER.cleanupBetweenTests();
	}

	@Test
	@SuppressWarnings("PMD.CloseResource")
	void sheepWandersAndNavigatesAcrossGrass()
	{
		FakeWorldServer world = TEST_MANAGER.getWorld();
		WorldTestHelper.fillBlockVolume(world, Blocks.GRASS_BLOCK.getDefaultState(),
				new BlockPos(GRASS_PAD_MIN, GRASS_PAD_Y, GRASS_PAD_MIN),
				new BlockPos(GRASS_PAD_MAX, GRASS_PAD_Y, GRASS_PAD_MAX));

		SheepEntity sheep = new SheepEntity(EntityType.SHEEP, world);
		sheep.setPosition(SHEEP_START_X, SHEEP_START_Y, SHEEP_START_Z);
		Assertions.assertTrue(world.addEntity(sheep));

		List<Goal> wanderGoals = EntityBrainTestHelper.retainGoals(sheep.goalSelector,
				goal -> goal instanceof WaterAvoidingRandomWalkingGoal);
		Assertions.assertEquals(1, wanderGoals.size());
		((WaterAvoidingRandomWalkingGoal) wanderGoals.get(0)).setExecutionChance(1);

		for (int tick = 0; tick < TICK_COUNT; tick++)
		{
			EntityTestHelper.tickEntity(sheep, 1);
			if (sheep.getDistanceSq(SHEEP_START_X, SHEEP_START_Y, SHEEP_START_Z) > MOVEMENT_THRESHOLD_SQUARED)
			{
				Assertions.assertFalse(sheep.getNavigator().noPath(),
						"Sheep should still have a path after moving toward its wandering destination");
				return;
			}
		}

		Assertions.fail("Sheep should move toward a wandering destination");
	}
}
