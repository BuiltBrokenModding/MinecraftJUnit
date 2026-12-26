package com.builtbroken.mc.testing.junit.helpers;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.crafting.IRecipeType;
import net.minecraft.world.World;

/** Utilities for checking blast furnace recipes in tests. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class BlastFurnaceHelper
{
	/**
	 * Asserts that blasting the input produces the expected output.
	 *
	 * @param world
	 *            the world whose recipes are checked
	 * @param expectedOutput
	 *            the expected result
	 * @param input
	 *            the item to blast
	 * @return the result produced by the matching recipe
	 */
	public static ItemStack assertBlasts(World world, ItemStack expectedOutput, ItemStack input)
	{
		return SingleInputRecipeHelper.assertProduces(world, IRecipeType.BLASTING, "blasting", expectedOutput, input);
	}

	/**
	 * Registers a recipe object with the world's recipe manager.
	 *
	 * @param world
	 *            the world whose recipe manager receives the recipe
	 * @param recipe
	 *            the blast furnace recipe to register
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
	 *            the blast furnace recipes to register
	 */
	public static void registerRecipes(World world, IRecipe<?>... recipes)
	{
		RecipeLoadingHelper.registerRecipes(world, recipes);
	}
}
