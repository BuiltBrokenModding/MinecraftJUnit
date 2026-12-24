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
    public void testRegistryUtilityCanBeInstantiated()
    {
        Assertions.assertNotNull(new ModRegistry());
    }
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

    @Test
    public void testRegistersBlockAndDefaultBlockItem()
    {
        ResourceLocation id = new ResourceLocation("minecraftjunit", "coverage_default_item");
        Block block = new Block(Block.Properties.create(Material.ROCK));

        Assertions.assertSame(block, ModRegistry.registerBlock(block, id.toString()));
        Assertions.assertSame(block, Registry.BLOCK.getOrDefault(id));
        Assertions.assertTrue(Registry.ITEM.getOrDefault(id) instanceof BlockItem);
    }

    @Test
    public void testRegistersBlockWithoutItem()
    {
        ResourceLocation id = new ResourceLocation("minecraftjunit", "coverage_no_item");
        Block block = new Block(Block.Properties.create(Material.ROCK));

        Assertions.assertSame(block, ModRegistry.registerBlock(block, null, id.toString()));
        Assertions.assertSame(block, Registry.BLOCK.getOrDefault(id));
        Assertions.assertFalse(Registry.ITEM.containsKey(id));
    }

    @Test
    public void testRejectsDuplicateBlockAndItemIds()
    {
        ResourceLocation blockId = new ResourceLocation("minecraftjunit", "coverage_duplicate_block");
        ModRegistry.registerBlock(new Block(Block.Properties.create(Material.ROCK)), null, blockId.toString());
        Assertions.assertThrows(IllegalArgumentException.class,
                () -> ModRegistry.registerBlock(new Block(Block.Properties.create(Material.ROCK)), null, blockId.toString()));

        ResourceLocation itemId = new ResourceLocation("minecraftjunit", "coverage_duplicate_item");
        Registry.register(Registry.ITEM, itemId, new Item(new Item.Properties()));
        Assertions.assertThrows(IllegalArgumentException.class,
                () -> ModRegistry.registerBlock(new Block(Block.Properties.create(Material.ROCK)), BlockItem.class, itemId.toString()));
        Assertions.assertFalse(Registry.BLOCK.containsKey(itemId));
    }

    public static class MissingPropertiesConstructor extends BlockItem
    {
        public MissingPropertiesConstructor(Block block)
        {
            super(block, new Item.Properties());
        }
    }
}