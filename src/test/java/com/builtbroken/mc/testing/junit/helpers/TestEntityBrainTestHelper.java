package com.builtbroken.mc.testing.junit.helpers;

import java.util.List;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.GoalSelector;
import net.minecraft.profiler.Profiler;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class TestEntityBrainTestHelper
{
	@Test
	void retainsGoalsMatchingPredicate()
	{
		GoalSelector selector = new GoalSelector(new Profiler(0L, () -> 0));
		AlwaysInactiveGoal firstRetainedGoal = new AlwaysInactiveGoal();
		OtherInactiveGoal secondRetainedGoal = new OtherInactiveGoal();
		selector.addGoal(0, firstRetainedGoal);
		selector.addGoal(1, secondRetainedGoal);
		selector.addGoal(2, new UnwantedInactiveGoal());

		List<Goal> retainedGoals = EntityBrainTestHelper.retainGoals(selector,
				goal -> goal instanceof AlwaysInactiveGoal || goal instanceof OtherInactiveGoal);

		Assertions.assertEquals(2, retainedGoals.size());
		Assertions.assertTrue(retainedGoals.contains(firstRetainedGoal));
		Assertions.assertTrue(retainedGoals.contains(secondRetainedGoal));
		Assertions.assertEquals(2, EntityBrainTestHelper.retainGoals(selector, goal -> true).size());
	}

	@Test
	void rejectsNullSelector()
	{
		Assertions.assertThrows(NullPointerException.class,
				() -> EntityBrainTestHelper.retainGoals(null, goal -> true));
	}

	@Test
	void rejectsNullGoalFilter()
	{
		Assertions.assertThrows(NullPointerException.class,
				() -> EntityBrainTestHelper.retainGoals(new GoalSelector(new Profiler(0L, () -> 0)), null));
	}

	private static class AlwaysInactiveGoal extends Goal
	{
		@Override
		public boolean shouldExecute()
		{
			return false;
		}
	}

	private static class OtherInactiveGoal extends Goal
	{
		@Override
		public boolean shouldExecute()
		{
			return false;
		}
	}

	private static class UnwantedInactiveGoal extends Goal
	{
		@Override
		public boolean shouldExecute()
		{
			return false;
		}
	}
}
