package com.builtbroken.tests.example;

import com.builtbroken.mc.testing.junit.TestManager;
import com.builtbroken.mc.testing.junit.helpers.DispenserHelper;
import com.builtbroken.mc.testing.junit.world.FakeWorldServer;
import net.minecraft.block.Blocks;
import net.minecraft.dispenser.IDispenseItemBehavior;
import net.minecraft.dispenser.ProxyBlockSource;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class TestDispenserHelper
{
	private static final TestManager testManager = new TestManager("dispenser_helper", Assertions::fail);
	private static final BlockPos DISPENSER_POS = new BlockPos(1, 2, 3);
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

	// PMD does not account for the callback-driven assertion when analyzing local
	// test data.
	@Test
	@SuppressWarnings("PMD.DataflowAnomalyAnalysis")
	void testDispensesFromWorldAndPosition()
	{
		world.setBlockState(DISPENSER_POS, Blocks.DISPENSER.getDefaultState(), 3);
		ItemStack input = new ItemStack(Items.STICK, 2);
		ItemStack expectedOutput = new ItemStack(Items.STICK);
		IDispenseItemBehavior behavior = (source, stack) ->
		{
			Assertions.assertEquals(DISPENSER_POS, source.getBlockPos());
			Assertions.assertEquals(Blocks.DISPENSER, source.getBlockState().getBlock());
			Assertions.assertSame(world, ((ProxyBlockSource) source).getWorld());
			stack.shrink(1);
			return stack;
		};

		ItemStack result = DispenserHelper.assertDispenses(world, DISPENSER_POS, behavior, expectedOutput, input);

		Assertions.assertTrue(ItemStack.areItemStacksEqual(expectedOutput, result));
		Assertions.assertEquals(2, input.getCount());
	}

	@Test
	void testDispensesFromExistingBlockSource()
	{
		ItemStack expectedOutput = new ItemStack(Items.ARROW, 2);
		IDispenseItemBehavior behavior = (source, stack) -> expectedOutput.copy();

		ItemStack result = DispenserHelper.assertDispenses(new ProxyBlockSource(world, DISPENSER_POS), behavior,
				expectedOutput, new ItemStack(Items.STICK));

		Assertions.assertTrue(ItemStack.areItemStacksEqual(expectedOutput, result));
	}

	@Test
	void testUnexpectedOutputFails()
	{
		Assertions.assertThrows(AssertionError.class, () -> DispenserHelper.assertDispenses(world, DISPENSER_POS,
				(source, stack) -> new ItemStack(Items.STICK), new ItemStack(Items.ARROW), new ItemStack(Items.STICK)));
	}
}
