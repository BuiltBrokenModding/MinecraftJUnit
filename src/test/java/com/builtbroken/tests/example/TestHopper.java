package com.builtbroken.tests.example;

import com.builtbroken.mc.testing.junit.TestManager;
import com.builtbroken.mc.testing.junit.world.FakeWorldServer;
import net.minecraft.block.Blocks;
import net.minecraft.block.HopperBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.tileentity.ChestTileEntity;
import net.minecraft.tileentity.HopperTileEntity;
import net.minecraft.util.Direction;
import net.minecraft.util.math.BlockPos;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class TestHopper
{
	private static final TestManager testManager = new TestManager("hopper", Assertions::fail);
	private static final BlockPos HOPPER_POS = new BlockPos(0, 1, 0);
	private static final BlockPos INPUT_CHEST_POS = HOPPER_POS.up();
	private static final BlockPos OUTPUT_CHEST_POS = HOPPER_POS.down();
	private static final int ITEM_COUNT = 3;
	private static final int TICK_COUNT = 32;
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
	void testMovesItemsFromChestAboveToChestBelowOverMultipleTicks()
	{
		world.setBlockState(INPUT_CHEST_POS, Blocks.CHEST.getDefaultState());
		world.setBlockState(HOPPER_POS,
				Blocks.HOPPER.getDefaultState().with(HopperBlock.FACING, Direction.DOWN));
		world.setBlockState(OUTPUT_CHEST_POS, Blocks.CHEST.getDefaultState());

		ChestTileEntity inputChest = (ChestTileEntity) world.getTileEntity(INPUT_CHEST_POS);
		HopperTileEntity hopper = (HopperTileEntity) world.getTileEntity(HOPPER_POS);
		ChestTileEntity outputChest = (ChestTileEntity) world.getTileEntity(OUTPUT_CHEST_POS);
		inputChest.setInventorySlotContents(0, new ItemStack(Items.DIAMOND, ITEM_COUNT));

		for (int tick = 0; tick < TICK_COUNT; tick++)
		{
			hopper.tick();
		}

		Assertions.assertTrue(inputChest.getStackInSlot(0).isEmpty(), "The input chest should be emptied.");
		Assertions.assertTrue(hopper.getStackInSlot(0).isEmpty(), "The hopper should have transferred its items.");
		Assertions.assertEquals(ITEM_COUNT, outputChest.getStackInSlot(0).getCount(),
				"The output chest should receive all items.");
	}
}