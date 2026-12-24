package com.builtbroken.tests.example;

import com.builtbroken.mc.testing.junit.TestManager;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.passive.BatEntity;
import net.minecraft.entity.passive.SheepEntity;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.world.World;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/**
 * Created by Dark(DarkGuardsman, Robert) on 1/2/2020.
 */
public class TestSpawning
{
    private static TestManager testManager = new TestManager("spawning", Assertions::fail);

    @AfterEach
    void afterEach() {
        testManager.cleanupBetweenTests();
    }

    @Test
    void spawnBat() {
        final World world = testManager.getWorld();
        world.setBlockState(BlockPos.ZERO, Blocks.DIRT.getDefaultState(), 3);

        //Create bat
        final BatEntity bat = new BatEntity(EntityType.BAT, world);
        bat.setPosition(1, 10, 1);

        //Spawn bat, returns true if spawned
        Assertions.assertTrue(world.addEntity(bat));

        //Check that bat was added to the world
        Assertions.assertTrue(world.getEntitiesWithinAABB(Entity.class, new AxisAlignedBB(0, 9, 0, 2, 12, 2)).contains(bat));
    }

    @Test
    void spawnSheep() {
        final World world = testManager.getWorld();
        world.setBlockState(BlockPos.ZERO, Blocks.DIRT.getDefaultState(), 3);

        //Create bat
        final SheepEntity sheep = new SheepEntity(EntityType.SHEEP, world);
        sheep.setPosition(1, 10, 1);

        //Spawn bat, returns true if spawned
        Assertions.assertTrue(world.addEntity(sheep));

        //Check that bat was added to the world
        Assertions.assertTrue(world.getEntitiesWithinAABB(Entity.class, new AxisAlignedBB(0, 9, 0, 2, 12, 2)).contains(sheep));
    }
}
