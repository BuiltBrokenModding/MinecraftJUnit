package com.builtbroken.mc.testing.junit.helpers;

import java.util.Objects;
import java.util.Optional;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.crafting.IRecipeType;
import net.minecraft.world.World;

/** Utilities for checking crafting recipes in tests. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class CraftingHelper
{
	/**
	 * Fills a standard crafting grid and asserts that its recipe produces the
	 * expected output. Input stacks are placed in row-major slot order; use
	 * {@link ItemStack#EMPTY} for empty slots.
	 *
	 * @param player
	 *            the player for the crafting container
	 * @param world
	 *            the world whose recipe manager is checked
	 * @param expectedOutput
	 *            the expected crafting result
	 * @param gridType
	 *            the standard crafting grid dimensions to use
	 * @param inputs
	 *            input stacks in row-major slot order
	 * @return the result produced by the matching recipe
	 */
	public static ItemStack assertCrafts(PlayerEntity player, World world, ItemStack expectedOutput,
			CraftingGridType gridType, ItemStack... inputs)
	{
		Objects.requireNonNull(gridType, "gridType");
		return assertCrafts(player, world, expectedOutput, gridType, gridType.getDefaultWidth(),
				gridType.getDefaultHeight(), inputs);
	}

	/**
	 * Registers a recipe object with the world's recipe manager.
	 *
	 * @param world
	 *            the world whose recipe manager receives the recipe
	 * @param recipe
	 *            the crafting recipe to register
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
	 *            the crafting recipes to register
	 */
	public static void registerRecipes(World world, IRecipe<?>... recipes)
	{
		RecipeLoadingHelper.registerRecipes(world, recipes);
	}

	/**
	 * Fills a crafting grid of the requested dimensions and asserts that its recipe
	 * produces the expected output. Input stacks are placed in row-major slot
	 * order; use {@link ItemStack#EMPTY} for empty slots.
	 *
	 * @param player
	 *            the player for the crafting container
	 * @param world
	 *            the world whose recipe manager is checked
	 * @param expectedOutput
	 *            the expected crafting result
	 * @param gridType
	 *            the crafting grid type
	 * @param width
	 *            the crafting grid width
	 * @param height
	 *            the crafting grid height
	 * @param inputs
	 *            input stacks in row-major slot order
	 * @return the result produced by the matching recipe
	 */
	public static ItemStack assertCrafts(PlayerEntity player, World world, ItemStack expectedOutput,
			CraftingGridType gridType, int width, int height, ItemStack... inputs)
	{
		Objects.requireNonNull(player, "player");
		Objects.requireNonNull(world, "world");
		Objects.requireNonNull(expectedOutput, "expectedOutput");
		Objects.requireNonNull(gridType, "gridType");
		Objects.requireNonNull(inputs, "inputs");
		if (width <= 0 || height <= 0)
		{
			throw new IllegalArgumentException("Crafting grid dimensions must be positive: " + width + "x" + height);
		}

		long slotCount = (long) width * height;
		if (slotCount > Integer.MAX_VALUE || inputs.length > slotCount)
		{
			throw new IllegalArgumentException("Too many input slots for crafting grid " + width + "x" + height);
		}

		CraftingInventory craftingGrid = new CraftingInventory(new TestCraftingContainer(player), width, height);
		for (int slot = 0; slot < inputs.length; slot++)
		{
			ItemStack input = Objects.requireNonNull(inputs[slot], "inputs[" + slot + "]");
			craftingGrid.setInventorySlotContents(slot, input.copy());
		}

		Optional<? extends IRecipe<CraftingInventory>> recipe = world.getRecipeManager().getRecipe(IRecipeType.CRAFTING,
				craftingGrid, world);
		if (!recipe.isPresent())
		{
			throw new AssertionError(
					"No crafting recipe matches the inputs in " + gridType + " grid " + width + "x" + height);
		}

		ItemStack actualOutput = recipe.get().getCraftingResult(craftingGrid);
		if (actualOutput == null || !ItemStack.areItemStacksEqual(expectedOutput, actualOutput))
		{
			throw new AssertionError("Expected crafting output " + expectedOutput + " but got " + actualOutput);
		}
		return actualOutput;
	}
}
