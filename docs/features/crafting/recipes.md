# Recipe testing

Use recipe helpers to exercise recipe loading and processing against a test world. Fake worlds do not load data-pack recipes automatically, so load the required recipes explicitly before testing them.

## Loading

Before testing recipes they need to be loaded first.

---

To load the vanilla recipes use the follow: 

```java
RecipeLoadingHelper.loadVanillaRecipes(world);
```

Only recommended for doing complex recipe testing that requires multiple vanilla recipes. Otherwise, stay with a limited set or mod specific recipes. Doing so avoids long test load times.

---

To load specific recipes run the following:

```java
RecipeLoadingHelper.loadRecipe(world, new ResourceLocation("examplemod", "recipes/example"), recipeFile);
```

This is useful to load not only modded recipes but also fake recipes purely for testing.

---

To load multiple recipes for a mod:

```java 
RecipeLoadingHelper.loadRecipes(world, ExampleMod.class, "examplemod");
RecipeLoadingHelper.loadRecipes(world, "examplemod", recipesDirectory);
```

## Crafting and processing support

The following guides describe supported crafting and item-processing tiles, including how their helpers exercise each tile:

- [Crafting grids](crafting-grids.md)
- [Stonecutter](stonecutter.md)
- [Furnace](furnace.md)
- [Blast furnace](blast-furnace.md)
- [Smoker](smoker.md)
- [Campfire](campfire.md)
- [Brewing stand](brewing-stand.md)
- [Anvil](anvil.md)

## Recipe loading API and example

- API source: [`RecipeLoadingHelper`](../../../src/main/java/com/builtbroken/mc/testing/junit/helpers/RecipeLoadingHelper.java)
- Recipe loading and crafting example: [`TestCrafting`](../../../src/test/java/com/builtbroken/tests/example/TestCrafting.java)