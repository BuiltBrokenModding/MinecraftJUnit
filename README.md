# MinecraftJUnit
Lib designed to support JUnit testing in a minecraft forge workspacegit 

## Loading recipe JSON in tests

Fake worlds do not load data-pack recipes automatically. `RecipeLoadingHelper` provides opt-in loading for vanilla resources, an individual JSON file, or all recipes under a mod's `data/<namespace>/recipes` resource directory. Recipes are parsed with Minecraft's registered recipe serializers and Forge conditions before they are added to the world's recipe manager.

```java
RecipeLoadingHelper.loadVanillaRecipes(world);

RecipeLoadingHelper.loadRecipe(world, new ResourceLocation("examplemod", "recipes/example"), recipeFile);

RecipeLoadingHelper.loadRecipes(world, ExampleMod.class, "examplemod");
// Or load a filesystem recipes directory directly:
RecipeLoadingHelper.loadRecipes(world, "examplemod", recipesDirectory);

CraftingHelper.assertCrafts(player, world, expectedOutput, CraftingGridType.CRAFTING_TABLE, inputs);
StonecuttingHelper.assertCuts(world, expectedStoneBricks, stoneInput);
PotionHelper.assertBrews(expectedPotion, inputPotion, ingredient);
AnvilHelper.assertRepairs(player, expectedOutput, damagedItem, repairMaterial);
AnvilHelper.assertRenames(player, namedItem, inputItem, "My Item");
```

Load the mod and register its recipe serializers before loading its recipes. The package form searches the selected class's class loader for `data/<namespace>/recipes` resources in folders and JARs.