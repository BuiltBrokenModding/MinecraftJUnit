package com.builtbroken.mc.testing.junit.helpers;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

/** Created by Dark(DarkGuardsman, Robert) on 12/26/2019. */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ReflectionHelpers
{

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
