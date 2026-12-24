package com.builtbroken.mc.testing.junit.helpers;

import java.util.List;
import java.util.Objects;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.crafting.IRecipeType;
import net.minecraft.world.World;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
final class SingleInputRecipeHelper
{
	@SuppressWarnings("PMD.DataflowAnomalyAnalysis")
	static <T extends IRecipe<IInventory>> ItemStack assertProduces(World world, IRecipeType<T> recipeType,
			String recipeName, ItemStack expectedOutput, ItemStack input)
	{
		Objects.requireNonNull(world, "world");
		Objects.requireNonNull(recipeType, "recipeType");
		Objects.requireNonNull(recipeName, "recipeName");
		Objects.requireNonNull(expectedOutput, "expectedOutput");
		Objects.requireNonNull(input, "input");

		Inventory recipeInput = new Inventory(1);
		recipeInput.setInventorySlotContents(0, input.copy());

		List<T> recipes = world.getRecipeManager().getRecipes(recipeType, recipeInput, world);
		if (recipes.isEmpty())
		{
			throw new AssertionError("No " + recipeName + " recipe matches input " + input);
		}

		ItemStack firstOutput = recipes.get(0).getCraftingResult(recipeInput);
		for (T recipe : recipes)
		{
			ItemStack actualOutput = recipe.getCraftingResult(recipeInput);
			if (actualOutput != null && ItemStack.areItemStacksEqual(expectedOutput, actualOutput))
			{
				return actualOutput;
			}
		}

		throw new AssertionError("Expected " + recipeName + " output " + expectedOutput + " but got " + firstOutput);
	}
}
