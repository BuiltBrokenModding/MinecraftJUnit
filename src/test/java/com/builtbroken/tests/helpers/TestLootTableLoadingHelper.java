package com.builtbroken.tests.helpers;

import com.builtbroken.mc.testing.junit.TestManager;
import com.builtbroken.mc.testing.junit.helpers.LootTableLoadingHelper;
import com.builtbroken.mc.testing.junit.world.FakeWorldServer;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Set;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.storage.loot.LootTable;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

@SuppressWarnings("PMD.CloseResource")
class TestLootTableLoadingHelper
{
	private static final TestManager TEST_MANAGER = new TestManager("loot_table_loading", Assertions::fail);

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
	void loadsVanillaLootTables()
	{
		FakeWorldServer world = TEST_MANAGER.getWorld();

		int loadedLootTableCount = LootTableLoadingHelper.loadVanillaLootTables(world.getServer());
		Set<ResourceLocation> lootTableKeys = world.getServer().getLootTableManager().getLootTableKeys();
		ResourceLocation cowTable = new ResourceLocation("minecraft", "entities/cow");

		Assertions.assertTrue(lootTableKeys.contains(cowTable), "Vanilla entity loot tables should be loaded.");
		Assertions.assertNotSame(LootTable.EMPTY_LOOT_TABLE,
				world.getServer().getLootTableManager().getLootTableFromLocation(cowTable));
		Assertions.assertEquals(loadedLootTableCount + 1, lootTableKeys.size(),
				"The reported count should exclude only the built-in empty table.");
	}

	@Test
	void loadsTargetedPackageLootTables() throws Exception
	{
		FakeWorldServer world = TEST_MANAGER.getWorld();
		Path dataDirectory = Paths.get(TestLootTableLoadingHelper.class.getResource("/fishing_data/data").toURI());
		Path resourcePackRoot = dataDirectory.getParent();

		int loadedLootTableCount = LootTableLoadingHelper.loadLootTables(world.getServer(), resourcePackRoot);
		Set<ResourceLocation> lootTableKeys = world.getServer().getLootTableManager().getLootTableKeys();
		ResourceLocation fishingTable = new ResourceLocation("minecraft", "gameplay/fishing");
		ResourceLocation cowTable = new ResourceLocation("minecraft", "entities/cow");

		Assertions.assertTrue(lootTableKeys.contains(fishingTable),
				"The selected package's fishing table should be loaded.");
		Assertions.assertFalse(lootTableKeys.contains(cowTable), "Unrequested vanilla tables should not be loaded.");
		Assertions.assertNotSame(LootTable.EMPTY_LOOT_TABLE,
				world.getServer().getLootTableManager().getLootTableFromLocation(fishingTable));
		Assertions.assertEquals(loadedLootTableCount + 1, lootTableKeys.size(),
				"The reported count should exclude only the built-in empty table.");
		Assertions.assertEquals(1, loadedLootTableCount, "Only the selected package's loot table should be loaded.");
	}

	@Test
	void rejectsNullServerForVanillaLootTables()
	{
		Assertions.assertThrows(AssertionError.class, () -> LootTableLoadingHelper.loadVanillaLootTables(null));
	}

	@Test
	void rejectsNullServerForPackageLootTables()
	{
		Assertions.assertThrows(AssertionError.class, () -> LootTableLoadingHelper.loadLootTables(null,
				Paths.get(TestLootTableLoadingHelper.class.getResource("/fishing_data/data").toURI()).getParent()));
	}

	@Test
	void rejectsNullResourcePackRoot()
	{
		Assertions.assertThrows(AssertionError.class,
				() -> LootTableLoadingHelper.loadLootTables(TEST_MANAGER.getWorld().getServer(), null));
	}

	@Test
	void rejectsNonDirectoryResourcePackPath()
	{
		Assertions.assertThrows(AssertionError.class,
				() -> LootTableLoadingHelper.loadLootTables(TEST_MANAGER.getWorld().getServer(),
						Paths.get(TestLootTableLoadingHelper.class
								.getResource("/fishing_data/data/minecraft/loot_tables/gameplay/fishing.json")
								.toURI())));
	}
}
