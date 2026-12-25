package com.builtbroken.tests.example;

import com.builtbroken.mc.testing.junit.TestManager;
import com.builtbroken.mc.testing.junit.helpers.WorldTestHelper;
import com.builtbroken.mc.testing.junit.testers.TestPlayer;
import com.builtbroken.mc.testing.junit.world.FakeWorldServer;
import java.util.List;
import net.minecraft.block.Blocks;
import net.minecraft.block.TNTBlock;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.item.TNTEntity;
import net.minecraft.entity.passive.SheepEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Direction;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Hand;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Explosion;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.common.ForgeHooks;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class TestTntWorld
{
	private static final TestManager TEST_MANAGER = new TestManager("tnt_world", Assertions::fail);
	private static final BlockPos TNT_POS = new BlockPos(0, 64, 0);
	private static final BlockPos BREAKABLE_BLOCK_POS = new BlockPos(0, 64, 1);
	private static final BlockPos RESISTANT_BLOCK_POS = new BlockPos(0, 64, -1);
	private static final BlockPos DISTANT_ENTITY_POS = new BlockPos(7, 64, 0);
	private FakeWorldServer world;
	private SheepEntity targetSheep;

	@BeforeEach
	void beforeEachTest()
	{
		world = TEST_MANAGER.getWorld();
	}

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
	void flintAndSteelIgnitesPlacedTntBlock()
	{
		world.setBlockState(TNT_POS, Blocks.TNT.getDefaultState(), 3);

		TNTEntity tnt = activateTntBlock();

		Assertions.assertEquals(Blocks.AIR.getDefaultState(), world.getBlockState(TNT_POS));
		Assertions.assertEquals(80, tnt.getFuse());
		Assertions.assertTrue(tnt.isAlive());
	}

	// This controlled explosion validates block resistance, sheep damage, and the
	// associated Forge hooks.
	@SuppressWarnings("PMD.JUnitTestContainsTooManyAsserts")
	@Test
	void explosionDamagesBlocksAndLivingEntitiesAndFiresForgeEvents()
	{
		world.setBlockState(BREAKABLE_BLOCK_POS, Blocks.STONE.getDefaultState(), 3);
		world.setBlockState(RESISTANT_BLOCK_POS, Blocks.OBSIDIAN.getDefaultState(), 3);
		targetSheep = new SheepEntity(EntityType.SHEEP, world);
		targetSheep.setPosition(DISTANT_ENTITY_POS.getX() + 0.5D, DISTANT_ENTITY_POS.getY(),
				DISTANT_ENTITY_POS.getZ() + 0.5D);
		Assertions.assertTrue(world.addEntity(targetSheep));
		float startingHealth = targetSheep.getHealth();

		TNTEntity tnt = new TNTEntity(world, TNT_POS.getX() + 0.5D, TNT_POS.getY(), TNT_POS.getZ() + 0.5D, null);
		tnt.setMotion(Vec3d.ZERO);
		tnt.setFuse(1);
		Assertions.assertTrue(world.addEntity(tnt));
		try (MockedStatic<ForgeEventFactory> eventFactory = Mockito.mockStatic(ForgeEventFactory.class,
				Mockito.CALLS_REAL_METHODS);
				MockedStatic<ForgeHooks> livingEvents = Mockito.mockStatic(ForgeHooks.class,
						Mockito.CALLS_REAL_METHODS))
		{
			tnt.tick();
			assertExplosionEventsFired(eventFactory);
			assertLivingDamageEventsFired(livingEvents);
		}

		Assertions.assertEquals(Blocks.AIR.getDefaultState(), world.getBlockState(BREAKABLE_BLOCK_POS));
		Assertions.assertEquals(Blocks.OBSIDIAN.getDefaultState(), world.getBlockState(RESISTANT_BLOCK_POS));
		Assertions.assertEquals(4.0F, startingHealth - targetSheep.getHealth());
	}

	// This end-to-end case checks fuse timing, world mutation, and event dispatch
	// at separate checkpoints.
	@SuppressWarnings("PMD.JUnitTestContainsTooManyAsserts")
	@Test
	void placedAndTriggeredTntExplodesAfterItsFuseTicks()
	{
		placeObsidianFloor();
		world.setBlockState(BREAKABLE_BLOCK_POS, Blocks.STONE.getDefaultState(), 3);
		world.setBlockState(TNT_POS, Blocks.TNT.getDefaultState(), 3);
		TNTEntity tnt = activateTntBlock();

		try (MockedStatic<ForgeEventFactory> eventFactory = Mockito.mockStatic(ForgeEventFactory.class,
				Mockito.CALLS_REAL_METHODS))
		{
			WorldTestHelper.assertBlockStateAfterTicks(world, BREAKABLE_BLOCK_POS, Blocks.STONE.getDefaultState(), 79,
					tnt::tick);
			Assertions.assertEquals(1, tnt.getFuse());
			assertNoExplosionEventsFired(eventFactory);

			WorldTestHelper.assertBlockStateAfterTicks(world, BREAKABLE_BLOCK_POS, Blocks.AIR.getDefaultState(), 1,
					tnt::tick);
			assertExplosionEventsFired(eventFactory);
		}
		Assertions.assertFalse(tnt.isAlive());
	}

	private void assertExplosionEventsFired(MockedStatic<ForgeEventFactory> eventFactory)
	{
		eventFactory.verify(() -> ForgeEventFactory.onExplosionStart(Mockito.eq(world), Mockito.any(Explosion.class)),
				Mockito.times(1));
		eventFactory.verify(() -> ForgeEventFactory.onExplosionDetonate(Mockito.eq(world), Mockito.any(Explosion.class),
				Mockito.anyList(), Mockito.anyDouble()), Mockito.times(1));
	}

	private void assertNoExplosionEventsFired(MockedStatic<ForgeEventFactory> eventFactory)
	{
		eventFactory.verify(() -> ForgeEventFactory.onExplosionStart(Mockito.eq(world), Mockito.any(Explosion.class)),
				Mockito.never());
		eventFactory.verify(() -> ForgeEventFactory.onExplosionDetonate(Mockito.eq(world), Mockito.any(Explosion.class),
				Mockito.anyList(), Mockito.anyDouble()), Mockito.never());
	}

	private void assertLivingDamageEventsFired(MockedStatic<ForgeHooks> livingEvents)
	{
		livingEvents.verify(() -> ForgeHooks.onLivingHurt(Mockito.eq(targetSheep), Mockito.any(DamageSource.class),
				Mockito.anyFloat()), Mockito.times(1));
		livingEvents.verify(() -> ForgeHooks.onLivingDamage(Mockito.eq(targetSheep), Mockito.any(DamageSource.class),
				Mockito.anyFloat()), Mockito.times(1));
	}

	private TNTEntity activateTntBlock()
	{
		TestPlayer igniter = TEST_MANAGER.getPlayer();
		igniter.setHeldItem(Hand.MAIN_HAND, new ItemStack(Items.FLINT_AND_STEEL));
		BlockRayTraceResult hit = new BlockRayTraceResult(
				new Vec3d(TNT_POS.getX() + 0.5D, TNT_POS.getY() + 0.5D, TNT_POS.getZ() + 0.5D), Direction.UP, TNT_POS,
				false);
		boolean activated = ((TNTBlock) Blocks.TNT).onBlockActivated(world.getBlockState(TNT_POS), world, TNT_POS,
				igniter, Hand.MAIN_HAND, hit);
		Assertions.assertTrue(activated);

		List<TNTEntity> primedTnt = world.getEntitiesWithinAABB(TNTEntity.class,
				new AxisAlignedBB(-1, 63, -1, 2, 66, 2));
		Assertions.assertEquals(1, primedTnt.size());
		return primedTnt.get(0);
	}

	private void placeObsidianFloor()
	{
		for (int x = -2; x <= 2; x++)
		{
			for (int z = -2; z <= 2; z++)
			{
				world.setBlockState(new BlockPos(x, TNT_POS.getY() - 1, z), Blocks.OBSIDIAN.getDefaultState(), 3);
			}
		}
	}
}
