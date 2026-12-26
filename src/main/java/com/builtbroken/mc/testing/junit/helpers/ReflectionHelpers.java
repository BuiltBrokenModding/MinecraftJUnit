package com.builtbroken.mc.testing.junit.helpers;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/**
 * Reflection shortcuts for reading and writing private or static final fields
 * that tests need to reach.
 *
 * <p>
 * {@link #removeFinal(Field)} and
 * {@link #setStaticField(Class, String, Object)} work by editing the
 * {@code modifiers} field of {@link Field}, which exists on Java 8 (the version
 * this project targets) but is not available on newer Java versions. All
 * methods bypass access checks, so use them only in tests.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ReflectionHelpers
{

	/**
	 * Makes a field accessible and strips its {@code final} modifier so it can be
	 * written. This only affects the given {@link Field} instance.
	 *
	 * @param field
	 *            the field to modify
	 * @return the same field, now accessible and non-final
	 * @throws Exception
	 *             if the {@code modifiers} field cannot be reached, for example on
	 *             Java 12 or newer
	 */
	@SuppressWarnings("PMD.AvoidAccessibilityAlteration")
	public static Field removeFinal(Field field) throws Exception
	{
		// Force to be accessible
		field.setAccessible(true);

		// Remove final modifier
		Field modifiersField = Field.class.getDeclaredField("modifiers");
		modifiersField.setAccessible(true);
		modifiersField.setInt(field, field.getModifiers() & ~Modifier.FINAL);

		return field;
	}

	/**
	 * Sets a static field declared directly on a class, including a {@code final}
	 * one.
	 *
	 * @param clss
	 *            the class that declares the field; superclasses are not searched
	 * @param fieldName
	 *            the name of the static field
	 * @param value
	 *            the new value
	 * @throws RuntimeException
	 *             wrapping the cause if the field does not exist or cannot be set
	 */
	public static void setStaticField(Class clss, String fieldName, Object value)
	{
		try
		{
			removeFinal(clss.getDeclaredField(fieldName)).set(null, value);
		} catch (Exception e)
		{
			throw new RuntimeException("Failed to set static final field [" + fieldName + "] on class [" + clss + "]",
					e);
		}
	}

	/**
	 * Reads a field regardless of its visibility.
	 *
	 * @param clss
	 *            the class that declares the field; superclasses are not searched
	 * @param fieldName
	 *            the name of the field
	 * @param object
	 *            the instance to read from, or {@code null} for a static field
	 * @return the field value
	 * @throws RuntimeException
	 *             wrapping the cause if the field does not exist or cannot be read
	 */
	@SuppressWarnings("PMD.AvoidAccessibilityAlteration")
	public static Object getPrivateField(Class<?> clss, String fieldName, Object object)
	{
		try
		{
			Field field = clss.getDeclaredField(fieldName);
			field.setAccessible(true);
			return field.get(object);
		} catch (Exception e)
		{
			throw new RuntimeException("Failed to get private field [" + fieldName + "] on [" + clss + "]", e);
		}
	}

	/**
	 * Writes a non-final field regardless of its visibility. Use
	 * {@link #setStaticField(Class, String, Object)} for {@code final} fields.
	 *
	 * @param clss
	 *            the class that declares the field; superclasses are not searched
	 * @param fieldName
	 *            the name of the field
	 * @param object
	 *            the instance to write to, or {@code null} for a static field
	 * @param value
	 *            the new value
	 * @throws RuntimeException
	 *             wrapping the cause if the field does not exist or cannot be set
	 */
	@SuppressWarnings("PMD.AvoidAccessibilityAlteration")
	public static void setPrivateField(Class clss, String fieldName, Object object, Object value)
	{
		try
		{
			Field field = clss.getDeclaredField(fieldName);
			field.setAccessible(true);
			field.set(object, value);
		} catch (Exception e)
		{
			throw new RuntimeException(e);
		}
	}
}
