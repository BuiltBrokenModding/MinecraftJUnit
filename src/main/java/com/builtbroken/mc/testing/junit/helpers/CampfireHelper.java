package com.builtbroken.mc.testing.junit.helpers;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipeType;
import net.minecraft.world.World;

/** Utilities for checking campfire cooking recipes in tests. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class CampfireHelper
{
	/**
	 * Asserts that cooking the input on a campfire produces the expected output.
	 *
	 * @return the result produced by the matching recipe
	 */
	public static ItemStack assertCooks(World world, ItemStack expectedOutput, ItemStack input)
	{
		return SingleInputRecipeHelper.assertProduces(world, IRecipeType.CAMPFIRE_COOKING, "campfire cooking",
				expectedOutput, input);
	}
}
