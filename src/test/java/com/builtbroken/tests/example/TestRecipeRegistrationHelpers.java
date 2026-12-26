package com.builtbroken.tests.example;

import com.builtbroken.mc.testing.junit.TestManager;
import com.builtbroken.mc.testing.junit.helpers.BlastFurnaceHelper;
import com.builtbroken.mc.testing.junit.helpers.CampfireHelper;
import com.builtbroken.mc.testing.junit.helpers.CraftingGridType;
import com.builtbroken.mc.testing.junit.helpers.CraftingHelper;
import com.builtbroken.mc.testing.junit.helpers.FurnaceHelper;
import com.builtbroken.mc.testing.junit.helpers.RecipeLoadingHelper;
import com.builtbroken.mc.testing.junit.helpers.SmokerHelper;
import com.builtbroken.mc.testing.junit.helpers.StonecuttingHelper;
import com.builtbroken.mc.testing.junit.testers.TestPlayer;
import com.builtbroken.mc.testing.junit.world.FakeWorldServer;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.crafting.BlastingRecipe;
import net.minecraft.item.crafting.CampfireCookingRecipe;
import net.minecraft.item.crafting.FurnaceRecipe;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.crafting.ShapelessRecipe;
import net.minecraft.item.crafting.SmokingRecipe;
import net.minecraft.item.crafting.StonecuttingRecipe;
import net.minecraft.util.NonNullList;
import net.minecraft.util.ResourceLocation;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class TestRecipeRegistrationHelpers
{
	private static final String MOD_ID = "minecraftjunit_registration";
	private static final TestManager testManager = new TestManager("recipe_registration_helpers", Assertions::fail);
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
	void testCraftingRecipeRegistration()
	{
		CraftingHelper.registerRecipe(world, new ShapelessRecipe(recipeId("crafting"), "", new ItemStack(Items.BOWL),
				NonNullList.withSize(1, Ingredient.fromItems(Items.DIAMOND))));
		Assertions.assertTrue(
				ItemStack.areItemStacksEqual(new ItemStack(Items.BOWL), CraftingHelper.assertCrafts(player, world,
						new ItemStack(Items.BOWL), CraftingGridType.PLAYER_INVENTORY, new ItemStack(Items.DIAMOND))));
	}

	@Test
	void testFurnaceRecipeRegistration()
	{
		FurnaceHelper.registerRecipe(world, new FurnaceRecipe(recipeId("furnace"), "",
				Ingredient.fromItems(Items.DIAMOND_ORE), new ItemStack(Items.DIAMOND), 0.7F, 200));
		Assertions.assertTrue(ItemStack.areItemStacksEqual(new ItemStack(Items.DIAMOND),
				FurnaceHelper.assertSmelts(world, new ItemStack(Items.DIAMOND), new ItemStack(Items.DIAMOND_ORE))));
	}

	@Test
	void testBlastFurnaceRecipeRegistration()
	{
		BlastFurnaceHelper.registerRecipe(world, new BlastingRecipe(recipeId("blasting"), "",
				Ingredient.fromItems(Items.GOLD_ORE), new ItemStack(Items.GOLD_INGOT), 0.7F, 100));
		Assertions.assertTrue(ItemStack.areItemStacksEqual(new ItemStack(Items.GOLD_INGOT), BlastFurnaceHelper
				.assertBlasts(world, new ItemStack(Items.GOLD_INGOT), new ItemStack(Items.GOLD_ORE))));
	}

	@Test
	void testCampfireRecipeRegistration()
	{
		CampfireHelper.registerRecipe(world, new CampfireCookingRecipe(recipeId("campfire"), "",
				Ingredient.fromItems(Items.COD), new ItemStack(Items.COOKED_COD), 0.35F, 600));
		Assertions.assertTrue(ItemStack.areItemStacksEqual(new ItemStack(Items.COOKED_COD),
				CampfireHelper.assertCooks(world, new ItemStack(Items.COOKED_COD), new ItemStack(Items.COD))));
	}

	@Test
	void testSmokerRecipeRegistration()
	{
		SmokerHelper.registerRecipe(world, new SmokingRecipe(recipeId("smoking"), "",
				Ingredient.fromItems(Items.SALMON), new ItemStack(Items.COOKED_SALMON), 0.35F, 100));
		Assertions.assertTrue(ItemStack.areItemStacksEqual(new ItemStack(Items.COOKED_SALMON),
				SmokerHelper.assertSmokes(world, new ItemStack(Items.COOKED_SALMON), new ItemStack(Items.SALMON))));
	}

	@Test
	void testStonecuttingRecipeRegistration()
	{
		StonecuttingHelper.registerRecipe(world, new StonecuttingRecipe(recipeId("stonecutting"), "",
				Ingredient.fromItems(Items.STONE), new ItemStack(Items.STONE_BRICKS)));
		Assertions.assertTrue(ItemStack.areItemStacksEqual(new ItemStack(Items.STONE_BRICKS),
				StonecuttingHelper.assertCuts(world, new ItemStack(Items.STONE_BRICKS), new ItemStack(Items.STONE))));
	}

	@Test
	void testRecipeRegistrationRejectsNullArguments()
	{
		Assertions.assertThrows(NullPointerException.class,
				() -> RecipeLoadingHelper.registerRecipe(null, furnaceRecipe("null_check")));
		Assertions.assertThrows(NullPointerException.class, () -> RecipeLoadingHelper.registerRecipe(world, null));
		Assertions.assertThrows(NullPointerException.class,
				() -> RecipeLoadingHelper.registerRecipes(null, furnaceRecipe("null_check")));
		Assertions.assertThrows(NullPointerException.class,
				() -> RecipeLoadingHelper.registerRecipes(world, (IRecipe<?>[]) null));
		Assertions.assertThrows(NullPointerException.class,
				() -> RecipeLoadingHelper.registerRecipes(world, furnaceRecipe("null_check"), null));
	}

	private static FurnaceRecipe furnaceRecipe(String path)
	{
		return new FurnaceRecipe(recipeId(path), "", Ingredient.fromItems(Items.IRON_ORE),
				new ItemStack(Items.IRON_INGOT), 0.7F, 200);
	}

	private static ResourceLocation recipeId(String path)
	{
		return new ResourceLocation(MOD_ID, path);
	}
}
