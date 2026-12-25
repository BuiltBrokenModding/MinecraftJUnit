package com.builtbroken.mc.testing.junit.helpers;

import java.util.Objects;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.container.RepairContainer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IWorldPosCallable;

/** Utilities for checking anvil operations in tests. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class AnvilHelper
{
	/**
	 * Asserts that repairing or combining the input items produces the expected
	 * output.
	 *
	 * @param player
	 *            the player used to perform the anvil operation
	 * @param expectedOutput
	 *            the expected result
	 * @param leftInput
	 *            the item placed in the left input slot
	 * @param rightInput
	 *            the item placed in the right input slot
	 * @return the result produced by the anvil operation
	 */
	public static ItemStack assertRepairs(PlayerEntity player, ItemStack expectedOutput, ItemStack leftInput,
			ItemStack rightInput)
	{
		return assertOutput(player, expectedOutput, leftInput, rightInput, null);
	}

	/**
	 * Asserts that renaming the input item produces the expected output.
	 *
	 * @param player
	 *            the player used to perform the anvil operation
	 * @param expectedOutput
	 *            the expected result
	 * @param input
	 *            the item to rename
	 * @param newName
	 *            the name to apply to the item
	 * @return the result produced by the anvil operation
	 */
	public static ItemStack assertRenames(PlayerEntity player, ItemStack expectedOutput, ItemStack input,
			String newName)
	{
		Objects.requireNonNull(newName, "newName");
		return assertOutput(player, expectedOutput, input, ItemStack.EMPTY, newName);
	}

	private static ItemStack assertOutput(PlayerEntity player, ItemStack expectedOutput, ItemStack leftInput,
			ItemStack rightInput, String newName)
	{
		Objects.requireNonNull(player, "player");
		Objects.requireNonNull(expectedOutput, "expectedOutput");
		Objects.requireNonNull(leftInput, "leftInput");
		Objects.requireNonNull(rightInput, "rightInput");

		RepairContainer anvil = new RepairContainer(0, player.inventory, IWorldPosCallable.DUMMY);
		anvil.getSlot(0).putStack(leftInput.copy());
		anvil.getSlot(1).putStack(rightInput.copy());
		if (newName != null)
		{
			anvil.updateItemName(newName);
		}
		anvil.updateRepairOutput();

		ItemStack actualOutput = anvil.getSlot(2).getStack().copy();
		if (actualOutput.isEmpty() || !ItemStack.areItemStacksEqual(expectedOutput, actualOutput))
		{
			throw new AssertionError("Expected anvil output " + expectedOutput + " (damage "
					+ expectedOutput.getDamage() + ", tag " + expectedOutput.getTag() + ") but got " + actualOutput
					+ " (damage " + actualOutput.getDamage() + ", tag " + actualOutput.getTag() + ")");
		}
		return actualOutput;
	}
}
