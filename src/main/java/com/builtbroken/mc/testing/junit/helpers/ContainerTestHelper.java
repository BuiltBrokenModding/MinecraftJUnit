package com.builtbroken.mc.testing.junit.helpers;

import java.util.Objects;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.container.ClickType;
import net.minecraft.inventory.container.Container;
import net.minecraft.inventory.container.Slot;
import net.minecraft.item.ItemStack;

/** Utilities for checking container slot and transfer behavior in tests. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ContainerTestHelper
{
	private static final String CONTAINER_PARAMETER = "container";

	/** Sets a container slot to a copy of the given stack. */
	public static void setSlot(Container container, int slotIndex, ItemStack stack)
	{
		Objects.requireNonNull(container, CONTAINER_PARAMETER);
		Objects.requireNonNull(stack, "stack");
		container.getSlot(slotIndex).putStack(stack.copy());
	}

	/** Asserts that a container slot contains the expected stack. */
	public static ItemStack assertSlot(Container container, int slotIndex, ItemStack expectedStack)
	{
		Objects.requireNonNull(container, CONTAINER_PARAMETER);
		Objects.requireNonNull(expectedStack, "expectedStack");

		ItemStack actualStack = container.getSlot(slotIndex).getStack().copy();
		assertStackEquals(expectedStack, actualStack, "container slot " + slotIndex);
		return actualStack;
	}

	/**
	 * Runs the supplied tick action the requested number of times, then asserts the
	 * slot contents.
	 */
	public static ItemStack assertSlotAfterTicks(Container container, int slotIndex, ItemStack expectedStack,
			int tickCount, Runnable tickAction)
	{
		Objects.requireNonNull(container, CONTAINER_PARAMETER);
		Objects.requireNonNull(expectedStack, "expectedStack");
		Objects.requireNonNull(tickAction, "tickAction");
		if (tickCount < 0)
		{
			throw new IllegalArgumentException("Tick count must not be negative: " + tickCount);
		}
		Slot slot = container.getSlot(slotIndex);

		for (int tick = 0; tick < tickCount; tick++)
		{
			tickAction.run();
		}

		ItemStack actualStack = slot.getStack().copy();
		assertStackEquals(expectedStack, actualStack, "container slot " + slotIndex);
		return actualStack;
	}

	/** Simulates a shift-click using the container's quick-move action. */
	public static void shiftClick(Container container, PlayerEntity player, int slotIndex)
	{
		Objects.requireNonNull(container, CONTAINER_PARAMETER);
		Objects.requireNonNull(player, "player");

		container.slotClick(slotIndex, 0, ClickType.QUICK_MOVE, player);
	}

	private static void assertStackEquals(ItemStack expectedStack, ItemStack actualStack, String description)
	{
		if (!ItemStack.areItemStacksEqual(expectedStack, actualStack))
		{
			throw new AssertionError(
					"Expected " + description + " to contain " + expectedStack + " but got " + actualStack);
		}
	}
}
