package com.builtbroken.mc.testing.junit.helpers;

import net.minecraft.entity.Entity;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

class TestEntityTestHelper
{
	private static final int TICK_COUNT = 4;

	@Test
	void ticksEntityRequestedNumberOfTimes()
	{
		Entity entity = Mockito.mock(Entity.class);

		EntityTestHelper.tickEntity(entity, TICK_COUNT);

		Mockito.verify(entity, Mockito.times(TICK_COUNT)).tick();
	}

	@Test
	void rejectsNullEntity()
	{
		Assertions.assertThrows(NullPointerException.class, () -> EntityTestHelper.tickEntity(null, TICK_COUNT));
	}

	@Test
	void rejectsNegativeTickCount()
	{
		Assertions.assertThrows(AssertionError.class,
				() -> EntityTestHelper.tickEntity(Mockito.mock(Entity.class), -1));
	}
}
