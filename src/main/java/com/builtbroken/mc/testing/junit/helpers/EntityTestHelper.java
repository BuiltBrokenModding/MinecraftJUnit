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
	 * <p>
	 * A negative tick count is rejected with an {@code assert}, so it raises
	 * {@link AssertionError} only when assertions are enabled; otherwise the entity
	 * is simply not ticked.
	 *
	 * @param entity
	 *            the entity to tick
	 * @param tickCount
	 *            the number of times to tick the entity, must not be negative
	 * @throws NullPointerException
	 *             if the entity is {@code null}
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
