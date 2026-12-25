package com.builtbroken.mc.testing.junit.helpers;

import java.util.Objects;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionBrewing;

/** Utilities for checking potion brewing conversions in tests. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class PotionHelper
{
	/**
	 * Asserts that brewing the input potion with the ingredient produces the
	 * expected output.
	 *
	 * @param expectedOutput
	 *            the expected result
	 * @param input
	 *            the input potion stack
	 * @param ingredient
	 *            the brewing ingredient stack
	 * @return the result produced by the brewing conversion
	 */
	public static ItemStack assertBrews(ItemStack expectedOutput, ItemStack input, ItemStack ingredient)
	{
		Objects.requireNonNull(expectedOutput, "expectedOutput");
		Objects.requireNonNull(input, "input");
		Objects.requireNonNull(ingredient, "ingredient");

		if (!PotionBrewing.hasConversions(input, ingredient))
		{
			throw new AssertionError("No brewing conversion matches input " + input + " and ingredient " + ingredient);
		}

		ItemStack actualOutput = PotionBrewing.doReaction(ingredient.copy(), input.copy());
		if (actualOutput == null || !ItemStack.areItemStacksEqual(expectedOutput, actualOutput))
		{
			throw new AssertionError("Expected brewing output " + expectedOutput + " but got " + actualOutput);
		}
		return actualOutput;
	}
}
