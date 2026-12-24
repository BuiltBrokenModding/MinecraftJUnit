package com.builtbroken.mc.testing.junit.helpers;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipeType;
import net.minecraft.world.World;

/** Utilities for checking smoker cooking recipes in tests. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class SmokerHelper
{
	/**
	 * Asserts that smoking the input produces the expected output.
	 *
	 * @return the result produced by the matching recipe
	 */
	public static ItemStack assertSmokes(World world, ItemStack expectedOutput, ItemStack input)
	{
		return SingleInputRecipeHelper.assertProduces(world, IRecipeType.SMOKING, "smoking", expectedOutput, input);
	}
}
