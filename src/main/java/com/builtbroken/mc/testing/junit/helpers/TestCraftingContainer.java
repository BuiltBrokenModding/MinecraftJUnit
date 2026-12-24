package com.builtbroken.mc.testing.junit.helpers;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.container.Container;
import net.minecraft.inventory.container.ContainerType;
import net.minecraft.item.ItemStack;

@SuppressWarnings("PMD.TestClassWithoutTestCases")
final class TestCraftingContainer extends Container
{
	private final PlayerEntity player;

	TestCraftingContainer(PlayerEntity player)
	{
		super(ContainerType.CRAFTING, 0);
		this.player = player;
	}

	@Override
	public ItemStack transferStackInSlot(PlayerEntity player, int index)
	{
		return ItemStack.EMPTY;
	}

	@Override
	@SuppressWarnings("PMD.CompareObjectsWithEquals")
	public boolean canInteractWith(PlayerEntity player)
	{
		return this.player == player;
	}
}
