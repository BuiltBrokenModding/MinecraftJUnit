package com.builtbroken.tests;

import com.builtbroken.mc.testing.junit.ModRegistry;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.registry.Registry;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class TestModRegistry
{
    @Test
    public void testInvalidBlockItemDoesNotPartiallyRegisterBlock()
    {
        ResourceLocation id = new ResourceLocation("minecraftjunit", "invalid_item_block");
        Block block = new Block(Block.Properties.create(Material.ROCK));

        Assertions.assertThrows(IllegalArgumentException.class,
                () -> ModRegistry.registerBlock(block, MissingPropertiesConstructor.class, id.toString()));

        Assertions.assertFalse(Registry.BLOCK.containsKey(id));
        Assertions.assertFalse(Registry.ITEM.containsKey(id));
    }

    public static class MissingPropertiesConstructor extends BlockItem
    {
        public MissingPropertiesConstructor(Block block)
        {
            super(block, new Item.Properties());
        }
    }
}