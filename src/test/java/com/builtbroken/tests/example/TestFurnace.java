package com.builtbroken.tests.example;

import com.builtbroken.mc.testing.junit.TestManager;
import com.builtbroken.mc.testing.junit.testers.TestPlayer;
import com.builtbroken.mc.testing.junit.world.FakeWorldServer;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.FurnaceTileEntity;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.Direction;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameType;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

/**
 * Example test showing how to unit test the minecraft furnace
 *
 * @author Tyler, Dark
 */
public class TestFurnace
{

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

    private static Stream<Arguments> provideWorldAndPlayer()
    {
        return Stream.of(Arguments.of(testManager.getWorld(), testManager.getPlayer()));
    }

    @ParameterizedTest
    @MethodSource("provideWorldAndPlayer")
    public void testSetBlock(FakeWorldServer world, TestPlayer player)
    {
        //Set
        world.setBlockState(BlockPos.ZERO, Blocks.FURNACE.getDefaultState());

        //Check block
        final BlockState state = world.getBlockState(BlockPos.ZERO);
        final Block block = state.getBlock();
        Assertions.assertEquals(block, Blocks.FURNACE, "Should be a furnace.");

        //check tile
        final TileEntity tile = world.getTileEntity(BlockPos.ZERO);
        Assertions.assertSame(tile.getClass(), FurnaceTileEntity.class, "World.getTileEntity() should have returned a furnace tile. Actually got " + tile);
    }

    @ParameterizedTest
    @MethodSource("provideWorldAndPlayer")
    public void testRemoveBlock(FakeWorldServer world, TestPlayer player)
    {
        //Goal of this test is to ensure our block cleans up properly when set to air
        //  in rare cases dirty tiles can remain due to bad setups

        //Place block
        world.setBlockState(BlockPos.ZERO, Blocks.FURNACE.getDefaultState());

        //Validate placement
        Assertions.assertEquals(world.getBlockState(BlockPos.ZERO).getBlock(), Blocks.FURNACE);
        Assertions.assertNotNull(world.getTileEntity(BlockPos.ZERO));

        //Remove block
        world.setBlockState(BlockPos.ZERO, Blocks.AIR.getDefaultState(), 3);
        Assertions.assertNull(world.getTileEntity(BlockPos.ZERO), "Tile should have been removed");
    }

    @ParameterizedTest
    @MethodSource("provideWorldAndPlayer")
    public void testReplaceBlock(FakeWorldServer world, TestPlayer player)
    {
        //Goal of this test is to ensure our block cleans up properly when set to air
        //  in rare cases dirty tiles can remain due to bad setups

        //Place block
        world.setBlockState(BlockPos.ZERO, Blocks.FURNACE.getDefaultState());

        //Validate placement
        Assertions.assertEquals(world.getBlockState(BlockPos.ZERO).getBlock(), Blocks.FURNACE);
        Assertions.assertNotNull(world.getTileEntity(BlockPos.ZERO));

        //Remove block
        world.setBlockState(BlockPos.ZERO, Blocks.DIRT.getDefaultState());
        Assertions.assertNull(world.getTileEntity(BlockPos.ZERO), "Tile should have been removed");
    }

    @ParameterizedTest
    @MethodSource("provideWorldAndPlayer")
    public void testPlacement(FakeWorldServer world, TestPlayer player)
    {
        BlockPos placementBase = new BlockPos(0, 4, 0);

        //Place something to click
        world.setBlockState(placementBase, Blocks.DIRT.getDefaultState());
        world.setBlockState(placementBase.up(), Blocks.AIR.getDefaultState(), 3);

        //Setup player
        player.setPosition(0, 5, 2);
        player.setGameType(GameType.SURVIVAL);
        player.setHeldItem(Hand.MAIN_HAND, new ItemStack(Blocks.FURNACE));

        //Place block through player
        ActionResultType actionResult = player.interactionManager.func_219441_a(player, world,
                player.getHeldItem(Hand.MAIN_HAND), Hand.MAIN_HAND,
                new BlockRayTraceResult(new Vec3d(0.5, 5, 0.5), Direction.UP, placementBase, false));

        //Validate success state, keep in mind there are more than 1 reason success happened
        Assertions.assertEquals(ActionResultType.SUCCESS, actionResult);

        //Check we consumed the item, closer to a check that we placed but not yet there
        Assertions.assertTrue(player.getHeldItem(Hand.MAIN_HAND).isEmpty());

        //Check block
        final BlockState state = world.getBlockState(placementBase.up()); //Block should be 1 above dirt
        final Block block = state.getBlock();
        Assertions.assertEquals(block, Blocks.FURNACE, "Should be a furnace.");
    }
}
