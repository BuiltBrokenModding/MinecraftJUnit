package com.builtbroken.tests.example;

import com.builtbroken.mc.testing.junit.TestManager;
import com.builtbroken.mc.testing.junit.helpers.CraftingHelper;
import com.builtbroken.mc.testing.junit.helpers.CraftingGridType;
import com.builtbroken.mc.testing.junit.testers.TestPlayer;
import com.builtbroken.mc.testing.junit.world.FakeWorldServer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.item.crafting.ShapelessRecipe;
import net.minecraft.util.NonNullList;
import net.minecraft.util.ResourceLocation;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

public class TestCrafting
{
    private static final TestManager testManager = new TestManager("crafting", Assertions::fail);
    private FakeWorldServer world;
    private TestPlayer player;

    @BeforeEach
    public void beforeEachTest()
    {
        world = testManager.getWorld();
        player = testManager.getPlayer();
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
    public void testPlayerInventoryCraftingGrid()
    {
        addRecipe("player_grid", new ItemStack(Items.TORCH, 4), Items.COAL, Items.STICK);

        ItemStack result = CraftingHelper.assertCrafts(player, world, new ItemStack(Items.TORCH, 4),
                CraftingGridType.PLAYER_INVENTORY,
                new ItemStack(Items.COAL), new ItemStack(Items.STICK));

        Assertions.assertEquals(new ItemStack(Items.TORCH, 4), result);
    }

    @Test
    public void testCraftingTableGrid()
    {
        addRecipe("crafting_table", new ItemStack(Items.BOWL), Items.STICK, Items.STICK, Items.STICK,
                Items.STICK, Items.STICK);

        ItemStack result = CraftingHelper.assertCrafts(player, world, new ItemStack(Items.BOWL),
                CraftingGridType.CRAFTING_TABLE,
                new ItemStack(Items.STICK), new ItemStack(Items.STICK), new ItemStack(Items.STICK),
                new ItemStack(Items.STICK), new ItemStack(Items.STICK));

        Assertions.assertEquals(new ItemStack(Items.BOWL), result);
    }

    @Test
    public void testPlayerInventoryGridRejectsTooManySlots()
    {
        addRecipe("player_grid_limit", new ItemStack(Items.BOWL), Items.STICK, Items.STICK, Items.STICK,
                Items.STICK, Items.STICK);

        Assertions.assertThrows(IllegalArgumentException.class, () -> CraftingHelper.assertCrafts(player, world,
                new ItemStack(Items.BOWL), CraftingGridType.PLAYER_INVENTORY,
                new ItemStack(Items.STICK), new ItemStack(Items.STICK), new ItemStack(Items.STICK),
                new ItemStack(Items.STICK), new ItemStack(Items.STICK)));
    }

    @Test
    public void testCustomCraftingGridSize()
    {
        addRecipe("custom_grid", new ItemStack(Items.BOWL), Items.STICK, Items.STICK, Items.STICK,
                Items.STICK, Items.STICK);

        ItemStack result = CraftingHelper.assertCrafts(player, world, new ItemStack(Items.BOWL),
                CraftingGridType.PLAYER_INVENTORY, 1, 5,
                new ItemStack(Items.STICK), new ItemStack(Items.STICK), new ItemStack(Items.STICK),
                new ItemStack(Items.STICK), new ItemStack(Items.STICK));

        Assertions.assertEquals(new ItemStack(Items.BOWL), result);
    }

    @Test
    public void testUnexpectedOutputFails()
    {
        addRecipe("unexpected_output", new ItemStack(Items.TORCH, 4), Items.COAL, Items.STICK);

        Assertions.assertThrows(AssertionError.class, () -> CraftingHelper.assertCrafts(player, world,
                new ItemStack(Items.BOWL), CraftingGridType.PLAYER_INVENTORY,
                new ItemStack(Items.COAL), new ItemStack(Items.STICK)));
    }

    private void addRecipe(String id, ItemStack output, Item... ingredients)
    {
        NonNullList<Ingredient> recipeIngredients = NonNullList.withSize(ingredients.length, Ingredient.EMPTY);
        for (int i = 0; i < ingredients.length; i++)
        {
            recipeIngredients.set(i, Ingredient.fromItems(ingredients[i]));
        }

        ShapelessRecipe recipe = new ShapelessRecipe(new ResourceLocation("minecraftjunit", id), "", output, recipeIngredients);
        world.getRecipeManager().func_223389_a(Arrays.<IRecipe<?>>asList(recipe));
    }
}