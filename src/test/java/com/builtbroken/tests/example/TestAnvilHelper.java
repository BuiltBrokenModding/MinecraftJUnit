package com.builtbroken.tests.example;

import com.builtbroken.mc.testing.junit.TestManager;
import com.builtbroken.mc.testing.junit.helpers.AnvilHelper;
import com.builtbroken.mc.testing.junit.testers.TestPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.text.StringTextComponent;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class TestAnvilHelper
{
	private static final TestManager testManager = new TestManager("anvil_helper", Assertions::fail);
	private TestPlayer player;

	@BeforeEach
	public void beforeEachTest()
	{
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
	void testVanillaMaterialRepair()
	{
		ItemStack damagedSword = new ItemStack(Items.IRON_SWORD);
		damagedSword.setDamage(100);
		ItemStack expectedOutput = new ItemStack(Items.IRON_SWORD);
		expectedOutput.setDamage(38);
		expectedOutput.setRepairCost(1);

		ItemStack result = AnvilHelper.assertRepairs(player, expectedOutput, damagedSword,
				new ItemStack(Items.IRON_INGOT));

		Assertions.assertTrue(ItemStack.areItemStacksEqual(expectedOutput, result));
	}

	@Test
	void testFailsWhenInputsCannotBeCombined()
	{
		Assertions.assertThrows(AssertionError.class, () -> AnvilHelper.assertRepairs(player,
				new ItemStack(Items.IRON_SWORD), new ItemStack(Items.IRON_SWORD), new ItemStack(Items.BARRIER)));
	}

	@Test
	void testUnexpectedOutputFails()
	{
		ItemStack damagedSword = new ItemStack(Items.IRON_SWORD);
		damagedSword.setDamage(100);

		Assertions.assertThrows(AssertionError.class, () -> AnvilHelper.assertRepairs(player,
				new ItemStack(Items.GOLDEN_SWORD), damagedSword, new ItemStack(Items.IRON_INGOT)));
	}

	@Test
	void testVanillaRename()
	{
		String newName = "Test Sword";
		ItemStack input = new ItemStack(Items.IRON_SWORD);
		ItemStack expectedOutput = input.copy();
		expectedOutput.setDisplayName(new StringTextComponent(newName));
		expectedOutput.setRepairCost(0);

		ItemStack result = AnvilHelper.assertRenames(player, expectedOutput, input, newName);

		Assertions.assertTrue(ItemStack.areItemStacksEqual(expectedOutput, result));
	}
}
