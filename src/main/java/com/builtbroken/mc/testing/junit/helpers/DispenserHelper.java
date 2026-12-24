package com.builtbroken.mc.testing.junit.helpers;

import java.util.Objects;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.minecraft.dispenser.IDispenseItemBehavior;
import net.minecraft.dispenser.IBlockSource;
import net.minecraft.dispenser.ProxyBlockSource;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** Utilities for checking dispenser behaviors in tests. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class DispenserHelper
{
	/**
	 * Asserts that a dispenser behavior produces the expected stack at the given
	 * world position.
	 *
	 * @return the stack returned by the dispenser behavior
	 */
	public static ItemStack assertDispenses(World world, BlockPos dispenserPosition, IDispenseItemBehavior behavior,
			ItemStack expectedOutput, ItemStack input)
	{
		Objects.requireNonNull(world, "world");
		Objects.requireNonNull(dispenserPosition, "dispenserPosition");
		return assertDispenses(new ProxyBlockSource(world, dispenserPosition), behavior, expectedOutput, input);
	}

	/**
	 * Asserts that a dispenser behavior produces the expected stack for the given
	 * block source.
	 *
	 * @return the stack returned by the dispenser behavior
	 */
	public static ItemStack assertDispenses(IBlockSource source, IDispenseItemBehavior behavior,
			ItemStack expectedOutput, ItemStack input)
	{
		Objects.requireNonNull(source, "source");
		Objects.requireNonNull(behavior, "behavior");
		Objects.requireNonNull(expectedOutput, "expectedOutput");
		Objects.requireNonNull(input, "input");

		ItemStack actualOutput = behavior.dispense(source, input.copy());
		if (actualOutput == null || !ItemStack.areItemStacksEqual(expectedOutput, actualOutput))
		{
			throw new AssertionError("Expected dispenser output " + expectedOutput + " but got " + actualOutput);
		}
		return actualOutput;
	}
}
