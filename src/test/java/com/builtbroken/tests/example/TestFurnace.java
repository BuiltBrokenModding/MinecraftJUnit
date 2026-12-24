package com.builtbroken.tests.example;

import com.builtbroken.mc.testing.junit.TestManager;
import com.builtbroken.mc.testing.junit.helpers.RecipeLoadingHelper;
import com.builtbroken.mc.testing.junit.testers.TestPlayer;
import com.builtbroken.mc.testing.junit.world.FakeWorldServer;
import java.io.IOException;
import java.util.stream.Stream;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.AbstractFurnaceBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.crafting.IRecipeType;
import net.minecraft.tileentity.FurnaceTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityType;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.Direction;
import net.minecraft.util.Hand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.GameType;
import net.minecraftforge.common.ForgeHooks;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * Example test showing how to unit test the minecraft furnace
 *
 * @author Tyler, Dark
 */
class TestFurnace
{
	private static final String WORLD_AND_PLAYER_SOURCE = "provideWorldAndPlayer";
	private static final int COAL_BURN_TICKS = 1601;
	private static final int IRON_ORE_PER_COAL = 8;

	static TestManager testManager = new TestManager("TestFurnace", Assertions::fail);

	@BeforeAll
	public static void beforeAllTests()
	{
		testManager.lockToCenterChunk(Assertions::fail);
	}

	@AfterAll
	public static void afterAllTests()
	{
		testManager.tearDownTest();
	}

	@BeforeEach
	public void beforeEachTest()
	{
		Assertions.assertNotNull(Blocks.FURNACE);
	}

	@AfterEach
	public void afterEachTest()
	{
		testManager.cleanupBetweenTests();
	}

	static Stream<Arguments> provideWorldAndPlayer()
	{
		return Stream.of(Arguments.of(testManager.getWorld(), testManager.getPlayer()));
	}

	@ParameterizedTest
	@MethodSource(WORLD_AND_PLAYER_SOURCE)
	void testSetBlock(FakeWorldServer world, TestPlayer player)
	{
		// Set
		world.setBlockState(BlockPos.ZERO, Blocks.FURNACE.getDefaultState());

		// Check block
		final BlockState state = world.getBlockState(BlockPos.ZERO);
		final Block block = state.getBlock();
		Assertions.assertEquals(block, Blocks.FURNACE, "Should be a furnace.");

		// check tile
		final TileEntity tile = world.getTileEntity(BlockPos.ZERO);
		Assertions.assertSame(tile.getClass(), FurnaceTileEntity.class,
				"World.getTileEntity() should have returned a furnace tile. Actually got " + tile);
	}

	@ParameterizedTest
	@MethodSource(WORLD_AND_PLAYER_SOURCE)
	void testRemoveBlock(FakeWorldServer world, TestPlayer player)
	{
		// Goal of this test is to ensure our block cleans up properly when set to air
		// in rare cases dirty tiles can remain due to bad setups

		// Place block
		world.setBlockState(BlockPos.ZERO, Blocks.FURNACE.getDefaultState());

		// Validate placement
		Assertions.assertEquals(world.getBlockState(BlockPos.ZERO).getBlock(), Blocks.FURNACE);
		Assertions.assertNotNull(world.getTileEntity(BlockPos.ZERO));

		// Remove block
		world.setBlockState(BlockPos.ZERO, Blocks.AIR.getDefaultState(), 3);
		Assertions.assertNull(world.getTileEntity(BlockPos.ZERO), "Tile should have been removed");
	}

	@ParameterizedTest
	@MethodSource(WORLD_AND_PLAYER_SOURCE)
	void testReplaceBlock(FakeWorldServer world, TestPlayer player)
	{
		// Goal of this test is to ensure our block cleans up properly when set to air
		// in rare cases dirty tiles can remain due to bad setups

		// Place block
		world.setBlockState(BlockPos.ZERO, Blocks.FURNACE.getDefaultState());

		// Validate placement
		Assertions.assertEquals(world.getBlockState(BlockPos.ZERO).getBlock(), Blocks.FURNACE);
		Assertions.assertNotNull(world.getTileEntity(BlockPos.ZERO));

		// Remove block
		world.setBlockState(BlockPos.ZERO, Blocks.DIRT.getDefaultState());
		Assertions.assertNull(world.getTileEntity(BlockPos.ZERO), "Tile should have been removed");
	}

	// TestManager owns and tears down the FakeWorldServer after each test.
	@SuppressWarnings("PMD.CloseResource")
	@Test
	void testBurnsCoalCompletelyWhileSmeltingIronOre() throws IOException
	{
		FakeWorldServer world = testManager.getWorld();
		Assertions.assertEquals(new ResourceLocation("minecraft", "furnace"), Registry.BLOCK.getKey(Blocks.FURNACE),
				"The vanilla furnace block should be registered.");
		Assertions.assertEquals(new ResourceLocation("minecraft", "furnace"),
				Registry.BLOCK_ENTITY_TYPE.getKey(TileEntityType.FURNACE),
				"The vanilla furnace tile type should be registered.");
		RecipeLoadingHelper.loadVanillaRecipes(world);
		ForgeHooks.updateBurns();
		Assertions.assertEquals(1600, ForgeHooks.getBurnTime(new ItemStack(Items.COAL)),
				"Vanilla coal should be available as furnace fuel.");
		world.setBlockState(BlockPos.ZERO, Blocks.FURNACE.getDefaultState());

		FurnaceTileEntity furnace = (FurnaceTileEntity) world.getTileEntity(BlockPos.ZERO);
		Assertions.assertNotNull(furnace, "The registered furnace block should create its registered tile.");
		Assertions.assertSame(world, furnace.getWorld(), "The furnace should be attached to its test world.");
		Assertions.assertFalse(world.isRemote, "The furnace should run on the server side.");
		furnace.setInventorySlotContents(0, new ItemStack(Items.IRON_ORE, IRON_ORE_PER_COAL));
		furnace.setInventorySlotContents(1, new ItemStack(Items.COAL));
		Assertions.assertTrue(world.getRecipeManager().getRecipe(IRecipeType.SMELTING, furnace, world).isPresent(),
				"The furnace should find the iron ore smelting recipe.");

		for (int tick = 0; tick < COAL_BURN_TICKS; tick++)
		{
			furnace = (FurnaceTileEntity) world.getTileEntity(BlockPos.ZERO);
			furnace.tick();
		}
		furnace = (FurnaceTileEntity) world.getTileEntity(BlockPos.ZERO);

		Assertions.assertTrue(furnace.getStackInSlot(0).isEmpty(),
				"All iron ore should be smelted; input=" + furnace.getStackInSlot(0) + ", output="
						+ furnace.getStackInSlot(2) + ", fuel=" + furnace.getStackInSlot(1));
		Assertions.assertTrue(furnace.getStackInSlot(1).isEmpty(), "The coal should be fully consumed.");
		Assertions.assertEquals(IRON_ORE_PER_COAL, furnace.getStackInSlot(2).getCount(),
				"One coal should smelt eight iron ingots.");
		Assertions.assertEquals(Items.IRON_INGOT, furnace.getStackInSlot(2).getItem(),
				"The furnace output should contain iron ingots.");
		Assertions.assertFalse(world.getBlockState(BlockPos.ZERO).get(AbstractFurnaceBlock.LIT),
				"The furnace should be unlit after the coal finishes burning.");
	}

	@ParameterizedTest
	@MethodSource(WORLD_AND_PLAYER_SOURCE)
	void testPlacement(FakeWorldServer world, TestPlayer player)
	{
		BlockPos placementBase = new BlockPos(0, 4, 0);

		// Place something to click
		world.setBlockState(placementBase, Blocks.DIRT.getDefaultState());
		world.setBlockState(placementBase.up(), Blocks.AIR.getDefaultState(), 3);

		// Setup player
		player.setPosition(0, 5, 2);
		player.setGameType(GameType.SURVIVAL);
		player.setHeldItem(Hand.MAIN_HAND, new ItemStack(Blocks.FURNACE));

		// Place block through player
		ActionResultType actionResult = player.interactionManager.func_219441_a(player, world,
				player.getHeldItem(Hand.MAIN_HAND), Hand.MAIN_HAND,
				new BlockRayTraceResult(new Vec3d(0.5, 5, 0.5), Direction.UP, placementBase, false));

		// Validate success state, keep in mind there are more than 1 reason success
		// happened
		Assertions.assertEquals(ActionResultType.SUCCESS, actionResult);

		// Check we consumed the item, closer to a check that we placed but not yet
		// there
		Assertions.assertTrue(player.getHeldItem(Hand.MAIN_HAND).isEmpty());

		// Check block
		final BlockState state = world.getBlockState(placementBase.up()); // Block should be 1 above
																			// dirt
		final Block block = state.getBlock();
		Assertions.assertEquals(block, Blocks.FURNACE, "Should be a furnace.");
	}
}
