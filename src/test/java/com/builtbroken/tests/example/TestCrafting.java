package com.builtbroken.tests.example;

import com.builtbroken.mc.testing.junit.TestManager;
import com.builtbroken.mc.testing.junit.helpers.CraftingHelper;
import com.builtbroken.mc.testing.junit.helpers.CraftingGridType;
import com.builtbroken.mc.testing.junit.helpers.RecipeLoadingHelper;
import com.builtbroken.mc.testing.junit.testers.TestPlayer;
import com.builtbroken.mc.testing.junit.world.FakeWorldServer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.item.crafting.ShapedRecipe;
import net.minecraft.item.crafting.ShapelessRecipe;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.NonNullList;
import net.minecraft.util.ResourceLocation;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Paths;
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
    public void testVanillaShapedCraftingTableRecipe()
    {
        registerRecipes(vanillaShapedRecipe("crafting_table", new ItemStack(Items.CRAFTING_TABLE), 2, 2,
                Ingredient.fromItems(Items.OAK_PLANKS), Ingredient.fromItems(Items.OAK_PLANKS),
                Ingredient.fromItems(Items.OAK_PLANKS), Ingredient.fromItems(Items.OAK_PLANKS)));

        ItemStack result = CraftingHelper.assertCrafts(player, world, new ItemStack(Items.CRAFTING_TABLE),
                CraftingGridType.PLAYER_INVENTORY,
                new ItemStack(Items.OAK_PLANKS), new ItemStack(Items.OAK_PLANKS),
                new ItemStack(Items.OAK_PLANKS), new ItemStack(Items.OAK_PLANKS));

        Assertions.assertTrue(ItemStack.areItemStacksEqual(new ItemStack(Items.CRAFTING_TABLE), result));
    }

    @Test
    public void testLoadVanillaRecipesAndCraft() throws IOException
    {
        int recipeCount = RecipeLoadingHelper.loadVanillaRecipes(world);

        Assertions.assertTrue(recipeCount > 0);
        IRecipe<?> oakPlanksRecipe = world.getRecipeManager().getRecipe(new ResourceLocation("minecraft", "oak_planks")).orElse(null);
        Assertions.assertNotNull(oakPlanksRecipe);
        Assertions.assertTrue(oakPlanksRecipe.getIngredients().get(0).test(new ItemStack(Items.OAK_LOG)));
        ItemStack result = CraftingHelper.assertCrafts(player, world, new ItemStack(Items.OAK_PLANKS, 4),
                CraftingGridType.PLAYER_INVENTORY, new ItemStack(Items.OAK_LOG));

        Assertions.assertTrue(ItemStack.areItemStacksEqual(new ItemStack(Items.OAK_PLANKS, 4), result));
    }

    @Test
    public void testLoadSelectedRecipeFileAndCraft() throws IOException, URISyntaxException
    {
        RecipeLoadingHelper.loadRecipe(world, new ResourceLocation("minecraftjunit", "file_recipe"),
                Paths.get(TestCrafting.class.getResource("/data/minecraftjunit/recipes/file_recipe.json").toURI()));

        ItemStack result = CraftingHelper.assertCrafts(player, world, new ItemStack(Items.OAK_PLANKS, 4),
                CraftingGridType.PLAYER_INVENTORY, new ItemStack(Items.OAK_LOG));

        Assertions.assertTrue(ItemStack.areItemStacksEqual(new ItemStack(Items.OAK_PLANKS, 4), result));
    }

    @Test
    public void testLoadedItemTagsDoNotLeakAndRecipeRemainsCraftable() throws IOException, URISyntaxException
    {
        ResourceLocation tagId = new ResourceLocation("minecraftjunit", "test_only_tag");
        Assertions.assertNull(ItemTags.getCollection().get(tagId));

        RecipeLoadingHelper.loadRecipe(world, new ResourceLocation("minecraftjunit", "tag_recipe"),
                Paths.get(TestCrafting.class.getResource("/data/minecraftjunit/tag_recipe.json").toURI()));

        Assertions.assertNull(ItemTags.getCollection().get(tagId));
        ItemStack result = CraftingHelper.assertCrafts(player, world, new ItemStack(Items.OAK_PLANKS, 4),
                CraftingGridType.PLAYER_INVENTORY, new ItemStack(Items.OAK_LOG));
        Assertions.assertTrue(ItemStack.areItemStacksEqual(new ItemStack(Items.OAK_PLANKS, 4), result));
    }

    @Test
    public void testLoadRecipePackageAndCraft() throws IOException
    {
        int recipeCount = RecipeLoadingHelper.loadRecipes(world, TestCrafting.class, "minecraftjunit");

        Assertions.assertEquals(2, recipeCount);
        ItemStack result = CraftingHelper.assertCrafts(player, world, new ItemStack(Items.STICK, 4),
                CraftingGridType.PLAYER_INVENTORY, new ItemStack(Items.OAK_PLANKS),
                new ItemStack(Items.OAK_PLANKS));

        Assertions.assertTrue(ItemStack.areItemStacksEqual(new ItemStack(Items.STICK, 4), result));
    }

    @Test
    public void testVanillaShapelessMushroomStewRecipe()
    {
        registerRecipes(vanillaShapelessRecipe("mushroom_stew", new ItemStack(Items.MUSHROOM_STEW),
                Items.RED_MUSHROOM, Items.BROWN_MUSHROOM, Items.BOWL));

        ItemStack result = CraftingHelper.assertCrafts(player, world, new ItemStack(Items.MUSHROOM_STEW),
                CraftingGridType.PLAYER_INVENTORY,
                new ItemStack(Items.BOWL), new ItemStack(Items.BROWN_MUSHROOM), new ItemStack(Items.RED_MUSHROOM));

        Assertions.assertTrue(ItemStack.areItemStacksEqual(new ItemStack(Items.MUSHROOM_STEW), result));
    }

    @Test
    public void testVanillaRecipeChainFromOakLogToTorches()
    {
        registerRecipes(
                vanillaShapelessRecipe("oak_planks", new ItemStack(Items.OAK_PLANKS, 4), Items.OAK_LOG),
                vanillaShapedRecipe("stick", new ItemStack(Items.STICK, 4), 1, 2,
                        Ingredient.fromItems(Items.OAK_PLANKS), Ingredient.fromItems(Items.OAK_PLANKS)),
                vanillaShapedRecipe("torch", new ItemStack(Items.TORCH, 4), 1, 2,
                        Ingredient.fromItems(Items.COAL, Items.CHARCOAL), Ingredient.fromItems(Items.STICK)));

        ItemStack planks = CraftingHelper.assertCrafts(player, world, new ItemStack(Items.OAK_PLANKS, 4),
                CraftingGridType.PLAYER_INVENTORY, new ItemStack(Items.OAK_LOG));
        ItemStack sticks = CraftingHelper.assertCrafts(player, world, new ItemStack(Items.STICK, 4),
                CraftingGridType.CRAFTING_TABLE,
                planks, ItemStack.EMPTY, ItemStack.EMPTY, planks);
        ItemStack torches = CraftingHelper.assertCrafts(player, world, new ItemStack(Items.TORCH, 4),
                CraftingGridType.CRAFTING_TABLE,
                ItemStack.EMPTY, new ItemStack(Items.COAL), ItemStack.EMPTY,
                ItemStack.EMPTY, sticks);

        Assertions.assertTrue(ItemStack.areItemStacksEqual(new ItemStack(Items.TORCH, 4), torches));
    }

    @Test
    public void testPlayerInventoryCraftingGrid()
    {
        addRecipe("player_grid", new ItemStack(Items.TORCH, 4), Items.COAL, Items.STICK);

        ItemStack result = CraftingHelper.assertCrafts(player, world, new ItemStack(Items.TORCH, 4),
                CraftingGridType.PLAYER_INVENTORY,
                new ItemStack(Items.COAL), new ItemStack(Items.STICK));

        Assertions.assertTrue(ItemStack.areItemStacksEqual(new ItemStack(Items.TORCH, 4), result));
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

        Assertions.assertTrue(ItemStack.areItemStacksEqual(new ItemStack(Items.BOWL), result));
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

        Assertions.assertTrue(ItemStack.areItemStacksEqual(new ItemStack(Items.BOWL), result));
    }

    @Test
    public void testUnexpectedOutputFails()
    {
        addRecipe("unexpected_output", new ItemStack(Items.TORCH, 4), Items.COAL, Items.STICK);

        Assertions.assertThrows(AssertionError.class, () -> CraftingHelper.assertCrafts(player, world,
                new ItemStack(Items.BOWL), CraftingGridType.PLAYER_INVENTORY,
                new ItemStack(Items.COAL), new ItemStack(Items.STICK)));
    }

    @Test
    public void testCraftingHelperRejectsInvalidArgumentsAndGridSizes()
    {
        ItemStack output = new ItemStack(Items.STICK);
        Assertions.assertThrows(NullPointerException.class,
                () -> CraftingHelper.assertCrafts(player, world, output, null, new ItemStack(Items.STICK)));
        Assertions.assertThrows(NullPointerException.class,
                () -> CraftingHelper.assertCrafts(null, world, output, CraftingGridType.PLAYER_INVENTORY, 1, 1));
        Assertions.assertThrows(NullPointerException.class,
                () -> CraftingHelper.assertCrafts(player, null, output, CraftingGridType.PLAYER_INVENTORY, 1, 1));
        Assertions.assertThrows(NullPointerException.class,
                () -> CraftingHelper.assertCrafts(player, world, null, CraftingGridType.PLAYER_INVENTORY, 1, 1));
        Assertions.assertThrows(NullPointerException.class,
                () -> CraftingHelper.assertCrafts(player, world, output, null, 1, 1));
        Assertions.assertThrows(NullPointerException.class,
                () -> CraftingHelper.assertCrafts(player, world, output, CraftingGridType.PLAYER_INVENTORY,
                        1, 1, (ItemStack[]) null));
        Assertions.assertThrows(IllegalArgumentException.class,
                () -> CraftingHelper.assertCrafts(player, world, output, CraftingGridType.PLAYER_INVENTORY, 0, 1));
        Assertions.assertThrows(IllegalArgumentException.class,
                () -> CraftingHelper.assertCrafts(player, world, output, CraftingGridType.PLAYER_INVENTORY, 1, 0));
        Assertions.assertThrows(IllegalArgumentException.class,
                () -> CraftingHelper.assertCrafts(player, world, output, CraftingGridType.PLAYER_INVENTORY,
                        Integer.MAX_VALUE, 2));
        Assertions.assertThrows(IllegalArgumentException.class,
                () -> CraftingHelper.assertCrafts(player, world, output, CraftingGridType.PLAYER_INVENTORY,
                        1, 1, new ItemStack(Items.STICK), new ItemStack(Items.STICK)));
        Assertions.assertThrows(NullPointerException.class,
                () -> CraftingHelper.assertCrafts(player, world, output, CraftingGridType.PLAYER_INVENTORY,
                        1, 1, (ItemStack) null));
    }

    @Test
    public void testCraftingHelperFailsWhenNoRecipeMatches()
    {
        Assertions.assertThrows(AssertionError.class,
                () -> CraftingHelper.assertCrafts(player, world, new ItemStack(Items.STICK),
                        CraftingGridType.PLAYER_INVENTORY, new ItemStack(Items.DIAMOND)));
    }

    @Test
    public void testCraftingHelperRejectsNullRecipeResult()
    {
        NonNullList<Ingredient> ingredients = NonNullList.withSize(1, Ingredient.fromItems(Items.DIAMOND));
        registerRecipes(new NullResultShapedRecipe(new ResourceLocation("minecraftjunit", "null_result"), ingredients));

        Assertions.assertThrows(AssertionError.class,
                () -> CraftingHelper.assertCrafts(player, world, new ItemStack(Items.STICK),
                        CraftingGridType.PLAYER_INVENTORY, new ItemStack(Items.DIAMOND)));
    }

    private void addRecipe(String id, ItemStack output, Item... ingredients)
    {
        NonNullList<Ingredient> recipeIngredients = NonNullList.withSize(ingredients.length, Ingredient.EMPTY);
        for (int i = 0; i < ingredients.length; i++)
        {
            recipeIngredients.set(i, Ingredient.fromItems(ingredients[i]));
        }

        ShapelessRecipe recipe = new ShapelessRecipe(new ResourceLocation("minecraftjunit", id), "", output, recipeIngredients);
        registerRecipes(recipe);
    }

    private ShapelessRecipe vanillaShapelessRecipe(String id, ItemStack output, Item... ingredients)
    {
        NonNullList<Ingredient> recipeIngredients = NonNullList.withSize(ingredients.length, Ingredient.EMPTY);
        for (int i = 0; i < ingredients.length; i++)
        {
            recipeIngredients.set(i, Ingredient.fromItems(ingredients[i]));
        }

        return new ShapelessRecipe(new ResourceLocation("minecraft", id), "", output, recipeIngredients);
    }

    private ShapedRecipe vanillaShapedRecipe(String id, ItemStack output, int width, int height, Ingredient... ingredients)
    {
        NonNullList<Ingredient> recipeIngredients = NonNullList.withSize(ingredients.length, Ingredient.EMPTY);
        for (int i = 0; i < ingredients.length; i++)
        {
            recipeIngredients.set(i, ingredients[i]);
        }

        return new ShapedRecipe(new ResourceLocation("minecraft", id), "", width, height, recipeIngredients, output);
    }

    private void registerRecipes(IRecipe<?>... recipes)
    {
        world.getRecipeManager().func_223389_a(Arrays.<IRecipe<?>>asList(recipes));
    }

    private static class NullResultShapedRecipe extends ShapedRecipe
    {
        private NullResultShapedRecipe(ResourceLocation id, NonNullList<Ingredient> ingredients)
        {
            super(id, "", 1, 1, ingredients, ItemStack.EMPTY);
        }

        @Override
        public ItemStack getCraftingResult(CraftingInventory inventory)
        {
            return null;
        }
    }
}