package com.builtbroken.mc.testing.junit.helpers;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.GoalSelector;
import net.minecraft.entity.ai.goal.PrioritizedGoal;

/** Utilities for configuring entity AI goals during tests. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class EntityBrainTestHelper
{
	/**
	 * Removes registered goals that do not match the supplied filter.
	 *
	 * @param selector
	 *            the goal selector to update
	 * @param goalFilter
	 *            the predicate that selects goals to retain
	 * @return the retained goals
	 */
	public static List<Goal> retainGoals(GoalSelector selector, Predicate<Goal> goalFilter)
	{
		Objects.requireNonNull(selector, "selector");
		Objects.requireNonNull(goalFilter, "goalFilter");

		Object goalsField = ReflectionHelpers.getPrivateField(GoalSelector.class, "goals", selector);
		assert goalsField instanceof Collection<?> : "GoalSelector goals field is not a collection";

		Collection<?> registeredGoals = (Collection<?>) goalsField;
		List<?> goalSnapshot = new ArrayList<>(registeredGoals);
		List<Goal> retainedGoals = new ArrayList<>();
		for (Object registeredGoal : goalSnapshot)
		{
			assert registeredGoal instanceof PrioritizedGoal : "GoalSelector contains an unexpected goal entry: "
					+ registeredGoal;

			Goal goal = ((PrioritizedGoal) registeredGoal).getGoal();
			if (goalFilter.test(goal))
			{
				retainedGoals.add(goal);
			} else
			{
				selector.removeGoal(goal);
			}
		}
		return retainedGoals;
	}
}
