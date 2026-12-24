package com.builtbroken.mc.testing.junit.helpers;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;

final class TestCraftingContainer extends Container
{
    private final PlayerEntity player;

    TestCraftingContainer(PlayerEntity player)
    {
        this.player = player;
    }

    @Override
    public ItemStack transferStackInSlot(PlayerEntity player, int index)
    {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean canInteractWith(PlayerEntity player)
    {
        return this.player == player;
    }
}