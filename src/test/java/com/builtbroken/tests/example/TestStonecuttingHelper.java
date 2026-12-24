package com.builtbroken.tests.example;

import com.builtbroken.mc.testing.junit.TestManager;
import com.builtbroken.mc.testing.junit.helpers.RecipeLoadingHelper;
import com.builtbroken.mc.testing.junit.helpers.StonecuttingHelper;
import com.builtbroken.mc.testing.junit.world.FakeWorldServer;
import java.io.IOException;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class TestStonecuttingHelper
{
	private static final TestManager testManager = new TestManager("stonecutting_helper", Assertions::fail);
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
	public void testVanillaStonecutting() throws IOException
	{
		RecipeLoadingHelper.loadVanillaRecipes(world);

		ItemStack result = StonecuttingHelper.assertCuts(world, new ItemStack(Items.STONE_BRICKS),
				new ItemStack(Items.STONE));

		Assertions.assertTrue(ItemStack.areItemStacksEqual(new ItemStack(Items.STONE_BRICKS), result));
	}

	@Test
	public void testFailsWhenNoRecipeMatches() throws IOException
	{
		RecipeLoadingHelper.loadVanillaRecipes(world);

		Assertions.assertThrows(AssertionError.class, () -> StonecuttingHelper.assertCuts(world,
				new ItemStack(Items.STONE_SLAB), new ItemStack(Items.BARRIER)));
	}

	@Test
	public void testUnexpectedOutputFails() throws IOException
	{
		RecipeLoadingHelper.loadVanillaRecipes(world);

		Assertions.assertThrows(AssertionError.class,
				() -> StonecuttingHelper.assertCuts(world, new ItemStack(Items.DIAMOND), new ItemStack(Items.STONE)));
	}
}
