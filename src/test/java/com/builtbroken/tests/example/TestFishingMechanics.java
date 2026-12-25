package com.builtbroken.tests.example;

import com.builtbroken.mc.testing.junit.TestManager;
import com.builtbroken.mc.testing.junit.helpers.LootTableLoadingHelper;
import com.builtbroken.mc.testing.junit.helpers.ReflectionHelpers;
import com.builtbroken.mc.testing.junit.testers.TestPlayer;
import com.builtbroken.mc.testing.junit.world.FakeWorldServer;
import java.nio.file.Path;
import java.nio.file.Paths;
import net.minecraft.entity.item.ItemEntity;
import net.minecraft.entity.projectile.FishingBobberEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.Hand;
import net.minecraft.util.math.AxisAlignedBB;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class TestFishingMechanics
{
	private static final TestManager TEST_MANAGER = new TestManager("fishing_mechanics", Assertions::fail);

	@AfterEach
	void afterEachTest()
	{
		TEST_MANAGER.cleanupBetweenTests();
	}

	@AfterAll
	static void afterAllTests()
	{
		TEST_MANAGER.tearDownTest();
	}

	@Test
	@SuppressWarnings("PMD.CloseResource")
	void fishingRodUsesLoadedLootTable() throws Exception
	{
		FakeWorldServer world = TEST_MANAGER.getWorld();
		Path dataDirectory = Paths.get(TestFishingMechanics.class.getResource("/fishing_data/data").toURI());
		Path resourcePackRoot = dataDirectory.getParent();

		LootTableLoadingHelper.loadLootTables(world.getServer(), resourcePackRoot);

		TestPlayer player = TEST_MANAGER.getPlayer();
		player.setHeldItem(Hand.MAIN_HAND, new ItemStack(Items.FISHING_ROD));

		Assertions.assertEquals(ActionResultType.SUCCESS, player.useItem(Hand.MAIN_HAND).getType());
		FishingBobberEntity bobber = player.fishingBobber;
		Assertions.assertNotNull(bobber, "Using the fishing rod should cast its hook.");
		Assertions.assertSame(bobber, world.getEntityByID(bobber.getEntityId()));

		ReflectionHelpers.setPrivateField(FishingBobberEntity.class, "ticksCatchable", bobber, Integer.valueOf(1));
		Assertions.assertEquals(ActionResultType.SUCCESS, player.useItem(Hand.MAIN_HAND).getType());

		AxisAlignedBB catchArea = new AxisAlignedBB(-32, -32, -32, 32, 128, 32);
		ItemEntity fish = world.getEntitiesWithinAABB(ItemEntity.class, catchArea).stream()
				.filter(item -> item.getItem().getItem() == Items.COD).findFirst().orElse(null);
		Assertions.assertNotNull(fish, "Reeling in the fishing hook should spawn the loot table's cod.");
		Assertions.assertEquals(Items.COD, fish.getItem().getItem());
	}
}
