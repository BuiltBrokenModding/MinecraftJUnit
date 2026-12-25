package com.builtbroken.tests.example;

import com.builtbroken.mc.testing.junit.helpers.RecipeLoadingHelper;
import java.io.IOException;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Paths;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
final class RecipeTestHelper
{
	private static final String NAMESPACE = "minecraftjunit_fixtures";
	private static final String RECIPE_RESOURCE_PATH = "/data/" + NAMESPACE + "/recipes/";

	static void loadRecipe(World world, String recipeName) throws IOException
	{
		URL recipeResource = RecipeTestHelper.class.getResource(RECIPE_RESOURCE_PATH + recipeName + ".json");
		if (recipeResource == null)
		{
			throw new IOException("Could not find recipe test resource " + recipeName);
		}

		try
		{
			RecipeLoadingHelper.loadRecipe(world, new ResourceLocation(NAMESPACE, recipeName),
					Paths.get(recipeResource.toURI()));
		} catch (URISyntaxException e)
		{
			throw new IOException("Could not resolve recipe test resource " + recipeName, e);
		}
	}
}
