package com.builtbroken.mc.testing.junit.capability;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.function.Consumer;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;

/**
 * Helpers for looking up and registering Forge capabilities in tests, where the
 * mod's normal setup code does not run.
 *
 * <p>
 * Forge keeps registered capabilities in a private map inside
 * {@link CapabilityManager}; this class reads it by reflection, so lookups
 * depend on Forge's internal field name ({@code providers} in Forge 1.14.4).
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class CapabilityUtils
{
	/**
	 * Finds the registered capability for a class.
	 *
	 * @param capClass
	 *            the class the capability was registered with
	 * @param <T>
	 *            the capability type
	 * @return the capability, or {@code null} if none is registered for the class
	 * @throws IllegalStateException
	 *             if Forge's capability map cannot be read
	 */
	@SuppressWarnings("unchecked")
	public static <T> Capability<T> getCapabilityForClass(Class<T> capClass)
	{
		return getCapabilityForClass(capClass, "providers");
	}

	@SuppressWarnings(
	{"unchecked", "PMD.AvoidAccessibilityAlteration"})
	static <T> Capability<T> getCapabilityForClass(Class<T> capClass, String providerFieldName)
	{
		try
		{
			Field capabilityMap = CapabilityManager.class.getDeclaredField(providerFieldName);
			capabilityMap.setAccessible(true);
			Object instanceMap = capabilityMap.get(CapabilityManager.INSTANCE);
			if (instanceMap instanceof Map)
			{
				return (Capability<T>) ((Map) instanceMap).get(capClass.getName().intern());
			}
		} catch (NoSuchFieldException | IllegalAccessException e)
		{
			throw new IllegalStateException("Didn't get Capability Providers", e);
		}

		throw new IllegalStateException("Didn't get Capability for Class");
	}

	/**
	 * Runs a registration call and then hands the resulting capability to a setter,
	 * which is how a mod normally fills its {@code @CapabilityInject} field.
	 *
	 * @param capClass
	 *            the class the capability is registered with
	 * @param registerCall
	 *            performs the registration, for example by calling
	 *            {@code CapabilityManager.INSTANCE.register(...)}; it receives
	 *            {@code null}
	 * @param settingCapField
	 *            receives the registered capability, which is {@code null} if the
	 *            registration did not register one for {@code capClass}
	 * @param <T>
	 *            the capability type
	 * @throws IllegalStateException
	 *             if Forge's capability map cannot be read
	 */
	public static <T> void setupCapability(Class<T> capClass, Consumer<Void> registerCall,
			Consumer<Capability<T>> settingCapField)
	{
		registerCall.accept(null);
		settingCapField.accept(getCapabilityForClass(capClass));
	}
}
