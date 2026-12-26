package com.builtbroken.mc.testing.junit.helpers;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.crafting.IRecipeType;
import net.minecraft.world.World;

/** Utilities for checking campfire cooking recipes in tests. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class CampfireHelper
{
	/**
	 * Asserts that cooking the input on a campfire produces the expected output.
	 *
	 * @param world
	 *            the world whose recipes are checked
	 * @param expectedOutput
	 *            the expected result
	 * @param input
	 *            the item to cook
	 * @return the result produced by the matching recipe
	 */
	public static ItemStack assertCooks(World world, ItemStack expectedOutput, ItemStack input)
	{
		return SingleInputRecipeHelper.assertProduces(world, IRecipeType.CAMPFIRE_COOKING, "campfire cooking",
				expectedOutput, input);
	}

	/**
	 * Registers a recipe object with the world's recipe manager.
	 *
	 * @param world
	 *            the world whose recipe manager receives the recipe
	 * @param recipe
	 *            the campfire cooking recipe to register
	 */
	public static void registerRecipe(World world, IRecipe<?> recipe)
	{
		RecipeLoadingHelper.registerRecipe(world, recipe);
	}

	/**
	 * Registers recipe objects with the world's recipe manager as one batch.
	 *
	 * @param world
	 *            the world whose recipe manager receives the recipes
	 * @param recipes
	 *            the campfire cooking recipes to register
	 */
	public static void registerRecipes(World world, IRecipe<?>... recipes)
	{
		RecipeLoadingHelper.registerRecipes(world, recipes);
	}
}
