package com.builtbroken.tests.world;

import net.minecraft.block.Block;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.passive.BatEntity;
import net.minecraft.item.crafting.RecipeManager;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.tags.NetworkTagManager;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.ChestTileEntity;
import net.minecraft.util.Direction;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.registry.Registry;
import com.builtbroken.mc.testing.junit.world.FakeWorld;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * JUnit test for {@link FakeWorld}
 * Created by robert on 11/13/2014.
 */
public class TestFakeWorld
{

    private FakeWorld world = FakeWorld.newWorld("fake");

    @Test
    public void testBlockRegistry()
    {
        Object block = Registry.BLOCK.getOrDefault(new ResourceLocation("sand"));
        Assertions.assertNotNull(block);
        Assertions.assertEquals(Blocks.SAND, block);
    }

    @Test
    public void testCreation()
    {
        Assertions.assertNotNull(world, "Failed to create world.");
    }

    @Test
    public void testEntityLookupByRuntimeId()
    {
        Entity entity = new BatEntity(EntityType.BAT, world);
        Assertions.assertTrue(world.addEntity(entity));

        Assertions.assertSame(entity, world.getEntityByID(entity.getEntityId()));
        Assertions.assertNull(world.getEntityByID(-1));
    }

    @Test
    public void testRemovedEntityIsNotFoundByRuntimeId()
    {
        Entity entity = new BatEntity(EntityType.BAT, world);
        world.addEntity(entity);

        entity.remove();

        Assertions.assertNull(world.getEntityByID(entity.getEntityId()));
    }

    @Test
    public void testRecipeManagerIsPersistent()
    {
        RecipeManager recipeManager = world.getRecipeManager();

        Assertions.assertNotNull(recipeManager);
        Assertions.assertSame(recipeManager, world.getRecipeManager());
    }

    @Test
    public void testScoreboardAndTagsArePersistent()
    {
        Scoreboard scoreboard = world.getScoreboard();
        NetworkTagManager tags = world.getTags();

        Assertions.assertSame(scoreboard, world.getScoreboard());
        Assertions.assertSame(tags, world.getTags());
    }

    @Test
    public void testNullPlacement()
    {
        try
        {
            world.setBlockState(new BlockPos(0, 0, 0), null);
            Assertions.fail("World didn't catch null block.");
        } catch (NullPointerException e)
        {
            //This should be thrown :)
        }
    }

    @Test
    public void testBlockPlacement()
    {
        Assertions.assertNotNull(Blocks.SAND, "Blocks.sand is null.");

        final BlockPos pos = new BlockPos(0, 0, 0);
        world.setBlockState(pos, Blocks.SAND.getDefaultState());

        BlockState blockState = world.getBlockState(pos);
        Block block = blockState.getBlock();
        Assertions.assertEquals(Blocks.SAND, block, "World.getBlockState() failed.");
    }

    @Test
    public void testTilePlacement()
    {
        Assertions.assertNotNull(Blocks.CHEST, "Blocks.sand is null.");

        BlockPos pos = new BlockPos(0, 0, 0);
        world.setBlockState(pos, Blocks.CHEST.getDefaultState().with(ChestBlock.FACING, Direction.NORTH));
        Block block = world.getBlockState(pos).getBlock();
        Assertions.assertEquals(Blocks.CHEST, block, "World.getBlockState() failed ");
        if (!(world.getTileEntity(pos) instanceof ChestTileEntity))
        {
            Assertions.fail("world.getTileEntity() returned the wrong tile\n" + world.getTileEntity(pos) + "  should equal TileEntityChest.");
        }

    }

    @Test
    public void testBlockRemoval()
    {
        BlockPos pos = new BlockPos(0, 0, 0);
        world.setBlockState(pos, Blocks.GRASS_BLOCK.getDefaultState());
        Assertions.assertEquals(Blocks.GRASS_BLOCK, world.getBlockState(pos).getBlock(), "World.getBlockState() failed.");
        world.setBlockState(pos, Blocks.AIR.getDefaultState(), 3);
        Assertions.assertEquals(Blocks.AIR, world.getBlockState(pos).getBlock(), "World.getBlockState() failed.");
    }

    @Test
    public void testTileRemoval()
    {
        BlockPos pos = new BlockPos(0, 0, 0);
        world.setBlockState(pos, Blocks.CHEST.getDefaultState().with(ChestBlock.FACING, Direction.NORTH));
        Assertions.assertEquals(Blocks.CHEST, world.getBlockState(pos).getBlock(), "World.getBlockState() failed, should be a chest.");
        Assertions.assertTrue(world.getTileEntity(pos) instanceof ChestTileEntity, "World.getTileEntity() should have returned a chest tile.");
        world.setBlockState(pos, Blocks.AIR.getDefaultState(), 3);
        Assertions.assertEquals(Blocks.AIR, world.getBlockState(pos).getBlock(), "World.getBlock() failed ");
        TileEntity tile = world.getTileEntity(pos);
        Assertions.assertTrue(tile == null, "World.getTile() should be null ");
    }
}
