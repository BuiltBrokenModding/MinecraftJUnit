package com.builtbroken.tests.example;

import com.builtbroken.mc.testing.junit.TestManager;
import com.builtbroken.mc.testing.junit.helpers.FurnaceHelper;
import com.builtbroken.mc.testing.junit.helpers.RecipeLoadingHelper;
import com.builtbroken.mc.testing.junit.world.FakeWorldServer;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;

public class TestFurnaceHelper
{
    private static final TestManager testManager = new TestManager("furnace_helper", Assertions::fail);
    private FakeWorldServer world;

    @BeforeEach
    public void beforeEachTest()
    {
        world = testManager.getWorld();
    }

    @AfterEach
    public void afterEachTest()
    {
        testManager.cleanupBetweenTests();
    }

    @AfterAll
    public static void afterAllTests()
    {
        testManager.tearDownTest();
    }

    @Test
    public void testVanillaIronOreSmelting() throws IOException
    {
        RecipeLoadingHelper.loadVanillaRecipes(world);

        ItemStack result = FurnaceHelper.assertSmelts(world, new ItemStack(Items.IRON_INGOT),
                new ItemStack(Items.IRON_ORE));

        Assertions.assertTrue(ItemStack.areItemStacksEqual(new ItemStack(Items.IRON_INGOT), result));
    }

    @Test
    public void testFailsWhenNoRecipeMatches() throws IOException
    {
        RecipeLoadingHelper.loadVanillaRecipes(world);

        Assertions.assertThrows(AssertionError.class,
                () -> FurnaceHelper.assertSmelts(world, new ItemStack(Items.IRON_INGOT), new ItemStack(Items.BARRIER)));
    }

    @Test
    public void testUnexpectedOutputFails() throws IOException
    {
        RecipeLoadingHelper.loadVanillaRecipes(world);

        Assertions.assertThrows(AssertionError.class,
                () -> FurnaceHelper.assertSmelts(world, new ItemStack(Items.GOLD_INGOT), new ItemStack(Items.IRON_ORE)));
    }
}