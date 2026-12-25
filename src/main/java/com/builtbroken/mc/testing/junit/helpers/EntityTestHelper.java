package com.builtbroken.mc.testing.junit.helpers;

import java.util.Objects;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.minecraft.entity.Entity;

/** Utilities for advancing entities during tests. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class EntityTestHelper
{
	/**
	 * Ticks the entity the requested number of times.
	 *
	 * @param entity
	 *            the entity to tick
	 * @param tickCount
	 *            the number of times to tick the entity
	 */
	public static void tickEntity(Entity entity, int tickCount)
	{
		Objects.requireNonNull(entity, "entity");
		assert tickCount >= 0 : "Tick count must not be negative: " + tickCount;

		for (int tick = 0; tick < tickCount; tick++)
		{
			entity.tick();
		}
	}
}
