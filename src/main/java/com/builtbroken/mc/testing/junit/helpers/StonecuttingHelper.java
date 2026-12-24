package com.builtbroken.mc.testing.junit.helpers;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipeType;
import net.minecraft.world.World;

/** Utilities for checking stonecutting recipes in tests. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class StonecuttingHelper
{
	/**
	 * Asserts that stonecutting the input produces the expected output.
	 *
	 * @return the result produced by the matching recipe
	 */
	public static ItemStack assertCuts(World world, ItemStack expectedOutput, ItemStack input)
	{
		return SingleInputRecipeHelper.assertProduces(world, IRecipeType.STONECUTTING, "stonecutting", expectedOutput,
				input);
	}
}
