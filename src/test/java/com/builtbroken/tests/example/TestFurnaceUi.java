package com.builtbroken.tests.example;

import com.builtbroken.mc.testing.junit.TestManager;
import com.builtbroken.mc.testing.junit.helpers.InventoryScreenTestHelper;
import com.builtbroken.mc.testing.junit.testers.TestPlayer;
import java.awt.image.BufferedImage;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.container.ChestContainer;
import net.minecraft.inventory.container.ClickType;
import net.minecraft.inventory.container.DispenserContainer;
import net.minecraft.inventory.container.FurnaceContainer;
import net.minecraft.inventory.container.SmokerContainer;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.IntArray;
import net.minecraft.util.text.StringTextComponent;
import net.minecraftforge.common.ForgeHooks;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Demonstrates server-side furnace container checks and a deliberately
 * schematic, software-rendered pixel probe. It does not initialize Minecraft's
 * client renderer.
 */
class TestFurnaceUi
{
	private static final int SCREEN_WIDTH = 320;
	private static final int SCREEN_HEIGHT = 240;
	private static final int FURNACE_WIDTH = 176;
	private static final int FURNACE_HEIGHT = 166;
	private static final TestManager TEST_MANAGER = new TestManager("furnace-ui", Assertions::fail);
	private TestPlayer player;
	private FurnaceContainer container;

	@BeforeEach
	void setUp()
	{
		player = TEST_MANAGER.getPlayer();
		ForgeHooks.updateBurns();
		container = new FurnaceContainer(0, player.inventory, new Inventory(3), new IntArray(4));
	}

	@AfterEach
	void cleanUp()
	{
		TEST_MANAGER.cleanupBetweenTests();
	}

	@AfterAll
	static void tearDown()
	{
		TEST_MANAGER.tearDownTest();
	}

	@Test
	@SuppressWarnings("PMD.JUnitTestContainsTooManyAsserts")
	void furnaceSlotsMatchExpectedLayout()
	{
		Assertions.assertEquals(39, container.inventorySlots.size(), "Furnace container slot count");
		InventoryScreenTestHelper.assertSlotLocation(container, 0, 56, 17);
		InventoryScreenTestHelper.assertSlotLocation(container, 1, 56, 53);
		InventoryScreenTestHelper.assertSlotLocation(container, 2, 116, 35);

		for (int row = 0; row < 3; row++)
		{
			for (int column = 0; column < 9; column++)
			{
				InventoryScreenTestHelper.assertSlotLocation(container, 3 + row * 9 + column, 8 + column * 18,
						84 + row * 18);
			}
		}

		for (int column = 0; column < 9; column++)
		{
			InventoryScreenTestHelper.assertSlotLocation(container, 30 + column, 8 + column * 18, 142);
		}
	}

	@Test
	@SuppressWarnings("PMD.JUnitTestContainsTooManyAsserts")
	void inventoryScreenLayoutsUseReusableSlotAssertions()
	{
		DispenserContainer dispenser = new DispenserContainer(0, player.inventory, new Inventory(9));
		Assertions.assertEquals(45, dispenser.inventorySlots.size(), "Dispenser container slot count");
		InventoryScreenTestHelper.assertSlotLocation(dispenser, 0, 62, 17);
		InventoryScreenTestHelper.assertSlotLocation(dispenser, 8, 98, 53);
		InventoryScreenTestHelper.assertSlotLocation(dispenser, 9, 8, 84);
		InventoryScreenTestHelper.assertSlotLocation(dispenser, 44, 152, 142);

		ChestContainer chest = ChestContainer.createGeneric9X3(0, player.inventory);
		Assertions.assertEquals(63, chest.inventorySlots.size(), "Three-row chest container slot count");
		InventoryScreenTestHelper.assertSlotLocation(chest, 0, 8, 18);
		InventoryScreenTestHelper.assertSlotLocation(chest, 26, 152, 54);
		InventoryScreenTestHelper.assertSlotLocation(chest, 27, 8, 85);
		InventoryScreenTestHelper.assertSlotLocation(chest, 54, 8, 143);

		SmokerContainer smoker = new SmokerContainer(0, player.inventory, new Inventory(3), new IntArray(4));
		Assertions.assertEquals(39, smoker.inventorySlots.size(), "Smoker container slot count");
		InventoryScreenTestHelper.assertSlotLocation(smoker, 0, 56, 17);
		InventoryScreenTestHelper.assertSlotLocation(smoker, 2, 116, 35);
		InventoryScreenTestHelper.assertSlotLocation(smoker, 38, 152, 142);
	}

	@Test
	@SuppressWarnings("PMD.JUnitTestContainsTooManyAsserts")
	void schematicRendererSupportsDifferentInventoryContainers()
	{
		DispenserContainer dispenser = new DispenserContainer(0, player.inventory, new Inventory(9));
		dispenser.getSlot(0).putStack(new ItemStack(Items.DIAMOND));
		BufferedImage dispenserPixels = InventoryScreenTestHelper.renderSchematic(dispenser, SCREEN_WIDTH,
				SCREEN_HEIGHT, 176, 166, -1);
		Assertions.assertEquals(SCREEN_WIDTH, dispenserPixels.getWidth(), "Dispenser schematic buffer width");
		InventoryScreenTestHelper.assertPixel(dispenserPixels, 142, 62, InventoryScreenTestHelper.ITEM_COLOR,
				"The dispenser schematic should paint its occupied slot.");

		ChestContainer chest = ChestContainer.createGeneric9X3(0, player.inventory);
		chest.getSlot(0).putStack(new ItemStack(Items.DIAMOND));
		BufferedImage chestPixels = InventoryScreenTestHelper.renderSchematic(chest, SCREEN_WIDTH, SCREEN_HEIGHT, 176,
				168, -1);
		InventoryScreenTestHelper.assertPixel(chestPixels, 88, 62, InventoryScreenTestHelper.ITEM_COLOR,
				"The chest schematic should paint its occupied slot.");

		SmokerContainer smoker = new SmokerContainer(0, player.inventory, new Inventory(3), new IntArray(4));
		smoker.getSlot(0).putStack(new ItemStack(Items.DIAMOND));
		BufferedImage smokerPixels = InventoryScreenTestHelper.renderSchematic(smoker, SCREEN_WIDTH, SCREEN_HEIGHT, 176,
				166, -1);
		InventoryScreenTestHelper.assertPixel(smokerPixels, 136, 62, InventoryScreenTestHelper.ITEM_COLOR,
				"The smoker schematic should paint its occupied slot.");
	}

	@Test
	void furnaceContainerAcceptsInputAndFuelAndRejectsInvalidItems()
	{
		ItemStack ore = new ItemStack(Items.IRON_ORE, 3);
		player.inventory.setItemStack(ore.copy());
		container.slotClick(0, 0, ClickType.PICKUP, player);
		Assertions.assertTrue(ItemStack.areItemStacksEqual(ore, container.getSlot(0).getStack()));
		Assertions.assertTrue(player.inventory.getItemStack().isEmpty());

		ItemStack coal = new ItemStack(Items.COAL, 2);
		player.inventory.setItemStack(coal.copy());
		container.slotClick(1, 0, ClickType.PICKUP, player);
		Assertions.assertTrue(ItemStack.areItemStacksEqual(coal, container.getSlot(1).getStack()));
		Assertions.assertTrue(player.inventory.getItemStack().isEmpty());

		ItemStack diamond = new ItemStack(Items.DIAMOND);
		player.inventory.setItemStack(diamond.copy());
		container.slotClick(1, 0, ClickType.PICKUP, player);
		Assertions.assertTrue(container.getSlot(1).getStack().isItemEqual(coal));
		Assertions.assertTrue(ItemStack.areItemStacksEqual(diamond, player.inventory.getItemStack()));

		ItemStack ingot = new ItemStack(Items.IRON_INGOT);
		player.inventory.setItemStack(ingot.copy());
		container.slotClick(2, 0, ClickType.PICKUP, player);
		Assertions.assertTrue(container.getSlot(2).getStack().isEmpty());
		Assertions.assertTrue(ItemStack.areItemStacksEqual(ingot, player.inventory.getItemStack()));
	}

	@Test
	void schematicPixelBufferDrawsOccupiedSlotAndItemTooltip()
	{
		ItemStack ore = new ItemStack(Items.IRON_ORE);
		ore.setDisplayName(new StringTextComponent("Test Ore"));
		player.inventory.setItemStack(ore.copy());
		container.slotClick(0, 0, ClickType.PICKUP, player);

		int guiLeft = (SCREEN_WIDTH - FURNACE_WIDTH) / 2;
		int guiTop = (SCREEN_HEIGHT - FURNACE_HEIGHT) / 2;
		BufferedImage pixels = InventoryScreenTestHelper.renderSchematic(container, SCREEN_WIDTH, SCREEN_HEIGHT,
				FURNACE_WIDTH, FURNACE_HEIGHT, 0);
		Assertions.assertEquals(SCREEN_WIDTH, pixels.getWidth(), "Furnace schematic buffer width");
		int slotPixelX = guiLeft + container.getSlot(0).xPos + 8;
		int slotPixelY = guiTop + container.getSlot(0).yPos + 8;
		InventoryScreenTestHelper.assertPixel(pixels, slotPixelX, slotPixelY, InventoryScreenTestHelper.ITEM_COLOR,
				"The schematic should paint the occupied input slot.");

		int tooltipX = guiLeft + container.getSlot(0).xPos + 20;
		int tooltipY = guiTop + container.getSlot(0).yPos;
		InventoryScreenTestHelper.assertPixel(pixels, tooltipX, tooltipY, InventoryScreenTestHelper.TOOLTIP_COLOR,
				"The simulated tooltip background should be present in the pixel buffer.");
		InventoryScreenTestHelper.assertHasPixel(pixels, tooltipX + 4, tooltipY + 4, 96, 18,
				InventoryScreenTestHelper.TOOLTIP_TEXT_COLOR, "The item name should produce tooltip text pixels.");
	}
}
