package com.builtbroken.tests.example;

import com.builtbroken.mc.testing.junit.TestManager;
import com.builtbroken.mc.testing.junit.helpers.BlastFurnaceHelper;
import com.builtbroken.mc.testing.junit.world.FakeWorldServer;
import java.io.IOException;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class TestBlastFurnaceHelper
{
	private static final TestManager testManager = new TestManager("blast_furnace_helper", Assertions::fail);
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
	void testGoldOreBlasting() throws IOException
	{
		RecipeTestHelper.loadRecipe(world, "blasting_gold_ore");

		ItemStack result = BlastFurnaceHelper.assertBlasts(world, new ItemStack(Items.GOLD_INGOT),
				new ItemStack(Items.GOLD_ORE));

		Assertions.assertTrue(ItemStack.areItemStacksEqual(new ItemStack(Items.GOLD_INGOT), result));
	}

	@Test
	void testFailsWhenNoRecipeMatches()
	{
		Assertions.assertThrows(AssertionError.class, () -> BlastFurnaceHelper.assertBlasts(world,
				new ItemStack(Items.GOLD_INGOT), new ItemStack(Items.BARRIER)));
	}

	@Test
	void testUnexpectedOutputFails()
	{
		Assertions.assertThrows(AssertionError.class, () -> BlastFurnaceHelper.assertBlasts(world,
				new ItemStack(Items.IRON_INGOT), new ItemStack(Items.GOLD_ORE)));
	}
}
