package com.builtbroken.mc.testing.junit.helpers;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.minecraft.item.ItemStack;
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
}
