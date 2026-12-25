package com.builtbroken.mc.testing.junit.helpers;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipeType;
import net.minecraft.world.World;

/** Utilities for checking furnace recipes in tests. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class FurnaceHelper
{
	/**
	 * Asserts that smelting the input produces the expected output.
	 *
	 * @param world
	 *            the world whose recipes are checked
	 * @param expectedOutput
	 *            the expected result
	 * @param input
	 *            the item to smelt
	 * @return the result produced by the matching recipe
	 */
	public static ItemStack assertSmelts(World world, ItemStack expectedOutput, ItemStack input)
	{
		return SingleInputRecipeHelper.assertProduces(world, IRecipeType.SMELTING, "furnace", expectedOutput, input);
	}
}
