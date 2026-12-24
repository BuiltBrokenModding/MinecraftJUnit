package com.builtbroken.tests.example;

import com.builtbroken.mc.testing.junit.helpers.PotionHelper;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.potion.PotionUtils;
import net.minecraft.potion.Potions;
import net.minecraft.util.registry.Bootstrap;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class TestPotionHelper
{
	@BeforeAll
	static void bootstrapMinecraft()
	{
		Bootstrap.register();
	}

	@Test
	void testVanillaWaterBottleBrewing()
	{
		ItemStack waterPotion = PotionUtils.addPotionToItemStack(new ItemStack(Items.POTION), Potions.WATER);
		ItemStack awkwardPotion = PotionUtils.addPotionToItemStack(new ItemStack(Items.POTION), Potions.AWKWARD);

		ItemStack result = PotionHelper.assertBrews(awkwardPotion, waterPotion, new ItemStack(Items.NETHER_WART));

		Assertions.assertTrue(ItemStack.areItemStacksEqual(awkwardPotion, result));
	}

	@Test
	void testFailsWhenNoBrewingConversionMatches()
	{
		Assertions.assertThrows(AssertionError.class,
				() -> PotionHelper.assertBrews(
						PotionUtils.addPotionToItemStack(new ItemStack(Items.POTION), Potions.WATER),
						PotionUtils.addPotionToItemStack(new ItemStack(Items.POTION), Potions.WATER),
						new ItemStack(Items.BARRIER)));
	}

	@Test
	void testUnexpectedPotionOutputFails()
	{
		Assertions.assertThrows(AssertionError.class,
				() -> PotionHelper.assertBrews(
						PotionUtils.addPotionToItemStack(new ItemStack(Items.POTION), Potions.MUNDANE),
						PotionUtils.addPotionToItemStack(new ItemStack(Items.POTION), Potions.WATER),
						new ItemStack(Items.NETHER_WART)));
	}
}
