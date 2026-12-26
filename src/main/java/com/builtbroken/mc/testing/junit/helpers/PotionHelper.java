package com.builtbroken.mc.testing.junit.helpers;

import java.util.Objects;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionBrewing;
import net.minecraftforge.common.brewing.BrewingRecipeRegistry;
import net.minecraftforge.common.brewing.IBrewingRecipe;

/** Utilities for checking potion brewing conversions in tests. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class PotionHelper
{
	/**
	 * Registers a brewing recipe with Forge's brewing registry.
	 *
	 * @param recipe
	 *            the brewing recipe to register
	 * @return true if the recipe was registered
	 */
	public static boolean registerRecipe(IBrewingRecipe recipe)
	{
		return BrewingRecipeRegistry.addRecipe(Objects.requireNonNull(recipe, "recipe"));
	}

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

		ItemStack actualOutput = BrewingRecipeRegistry.getOutput(input.copy(), ingredient.copy());
		if ((actualOutput == null || actualOutput.isEmpty()) && PotionBrewing.hasConversions(input, ingredient))
		{
			actualOutput = PotionBrewing.doReaction(ingredient.copy(), input.copy());
		}
		if (actualOutput == null || actualOutput.isEmpty())
		{
			throw new AssertionError("No brewing conversion matches input " + input + " and ingredient " + ingredient);
		}
		if (!ItemStack.areItemStacksEqual(expectedOutput, actualOutput))
		{
			throw new AssertionError("Expected brewing output " + expectedOutput + " but got " + actualOutput);
		}
		return actualOutput;
	}
}
