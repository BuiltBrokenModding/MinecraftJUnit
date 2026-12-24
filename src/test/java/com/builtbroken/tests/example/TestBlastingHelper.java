package com.builtbroken.tests.example;

import com.builtbroken.mc.testing.junit.TestManager;
import com.builtbroken.mc.testing.junit.helpers.BlastingHelper;
import com.builtbroken.mc.testing.junit.helpers.RecipeLoadingHelper;
import com.builtbroken.mc.testing.junit.world.FakeWorldServer;
import java.io.IOException;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class TestBlastingHelper
{
	private static final TestManager testManager = new TestManager("blasting_helper", Assertions::fail);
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
	public void testVanillaGoldOreBlasting() throws IOException
	{
		RecipeLoadingHelper.loadVanillaRecipes(world);

		ItemStack result = BlastingHelper.assertBlasts(world, new ItemStack(Items.GOLD_INGOT),
				new ItemStack(Items.GOLD_ORE));

		Assertions.assertTrue(ItemStack.areItemStacksEqual(new ItemStack(Items.GOLD_INGOT), result));
	}

	@Test
	public void testFailsWhenNoRecipeMatches() throws IOException
	{
		RecipeLoadingHelper.loadVanillaRecipes(world);

		Assertions.assertThrows(AssertionError.class, () -> BlastingHelper.assertBlasts(world,
				new ItemStack(Items.GOLD_INGOT), new ItemStack(Items.BARRIER)));
	}

	@Test
	public void testUnexpectedOutputFails() throws IOException
	{
		RecipeLoadingHelper.loadVanillaRecipes(world);

		Assertions.assertThrows(AssertionError.class, () -> BlastingHelper.assertBlasts(world,
				new ItemStack(Items.IRON_INGOT), new ItemStack(Items.GOLD_ORE)));
	}
}
