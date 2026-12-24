package com.builtbroken.mc.testing.junit.helpers;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.FurnaceRecipe;
import net.minecraft.item.crafting.IRecipeType;
import net.minecraft.world.World;

import java.util.Objects;
import java.util.Optional;

/**
 * Utilities for checking furnace recipes in tests.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class FurnaceHelper
{
    /**
     * Asserts that smelting the input produces the expected output.
     *
     * @return the result produced by the matching recipe
     */
    public static ItemStack assertSmelts(World world, ItemStack expectedOutput, ItemStack input)
    {
        Objects.requireNonNull(world, "world");
        Objects.requireNonNull(expectedOutput, "expectedOutput");
        Objects.requireNonNull(input, "input");

        Inventory furnaceInput = new Inventory(1);
        furnaceInput.setInventorySlotContents(0, input.copy());

        Optional<FurnaceRecipe> recipe = world.getRecipeManager()
                .getRecipe(IRecipeType.SMELTING, furnaceInput, world);
        if (!recipe.isPresent())
        {
            throw new AssertionError("No furnace recipe matches input " + input);
        }

        ItemStack actualOutput = recipe.get().getCraftingResult(furnaceInput);
        if (actualOutput == null || !ItemStack.areItemStacksEqual(expectedOutput, actualOutput))
        {
            throw new AssertionError("Expected furnace output " + expectedOutput + " but got " + actualOutput);
        }
        return actualOutput;
    }
}