package com.builtbroken.mc.testing.junit.helpers;

import com.builtbroken.mc.testing.junit.TestManager;
import com.builtbroken.mc.testing.junit.testers.TestPlayer;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.container.Container;
import net.minecraft.inventory.container.ContainerType;
import net.minecraft.inventory.container.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class TestContainerTestHelper
{
	private static final TestManager TEST_MANAGER = new TestManager("container_test_helper", Assertions::fail);
	private TestPlayer player;

	@BeforeEach
	void beforeEachTest()
	{
		player = TEST_MANAGER.getPlayer();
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
	void setsAndAssertsSlotContents()
	{
		TestContainer container = new TestContainer();
		ItemStack expected = new ItemStack(Items.DIAMOND, 3);

		ContainerTestHelper.setSlot(container, 0, expected);

		ContainerTestHelper.assertSlot(container, 0, expected);
		Assertions.assertEquals(3, expected.getCount(), "Setting a slot should not mutate the supplied stack.");
	}

	@Test
	void assertsSlotContentsAfterEachTick()
	{
		TestContainer container = new TestContainer();
		ContainerTestHelper.setSlot(container, 0, new ItemStack(Items.DIAMOND));

		ContainerTestHelper.assertSlotAfterTicks(container, 0, new ItemStack(Items.DIAMOND, 4), 3,
				() -> container.getSlot(0).getStack().grow(1));

		Assertions.assertEquals(4, container.getSlot(0).getStack().getCount());
	}

	@Test
	void shiftClickMovesStackAndUpdatesBothSlots()
	{
		TestContainer container = new TestContainer();
		ItemStack expected = new ItemStack(Items.DIAMOND, 5);
		ContainerTestHelper.setSlot(container, 0, expected);

		ContainerTestHelper.shiftClick(container, player, 0);

		Assertions.assertTrue(ContainerTestHelper.assertSlot(container, 0, ItemStack.EMPTY).isEmpty());
		Assertions.assertTrue(
				ItemStack.areItemStacksEqual(expected, ContainerTestHelper.assertSlot(container, 1, expected)));
	}

	@SuppressWarnings("PMD.TestClassWithoutTestCases")
	private static final class TestContainer extends Container
	{
		private final Inventory inventory = new Inventory(2);

		private TestContainer()
		{
			super(ContainerType.CRAFTING, 0);
			addSlot(new Slot(inventory, 0, 0, 0));
			addSlot(new Slot(inventory, 1, 0, 0));
		}

		@Override
		public ItemStack transferStackInSlot(PlayerEntity player, int index)
		{
			if (index != 0 || getSlot(0).getStack().isEmpty() || !getSlot(1).getStack().isEmpty())
			{
				return ItemStack.EMPTY;
			}

			ItemStack movedStack = getSlot(0).getStack().copy();
			getSlot(1).putStack(movedStack.copy());
			getSlot(0).putStack(ItemStack.EMPTY);
			return movedStack;
		}

		@Override
		public boolean canInteractWith(PlayerEntity player)
		{
			return true;
		}
	}
}
