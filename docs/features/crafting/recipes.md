# Recipe testing

Recipe tests have two parts: load the recipe into the test world's recipe manager, then assert that the appropriate crafting or processing helper produces the expected result. Fake worlds do not load data-pack recipes automatically, so recipes must be loaded explicitly. Prefer loading only the recipes a test needs; loading every vanilla recipe is convenient for multi-step vanilla crafting tests but can increase test time.

## Loading recipes

`RecipeLoadingHelper` supports these sources:

| Source | Example | Notes |
| --- | --- | --- |
| Vanilla recipe resources on the runtime classpath | `loadVanillaRecipes(world)` | Loads all available `minecraft` recipes; use when a test needs several vanilla recipes. |
| One JSON file | `loadRecipe(world, recipeId, recipeFile)` | Assigns the supplied namespaced ID to the JSON recipe. Returns `false` when Forge conditions prevent loading it. |
| A mod or test classpath | `loadRecipes(world, resourceClass, namespace)` | Loads JSON files under `data/<namespace>/recipes` visible to that class's class loader. |
| A recipes directory on disk | `loadRecipes(world, namespace, recipeDirectory)` | Loads JSON files recursively; IDs are derived from paths relative to the recipes directory. |

For example, load a mod's packaged recipe resources or a directory of test fixtures:

```java
int modRecipeCount = RecipeLoadingHelper.loadRecipes(world, ExampleMod.class, "examplemod");
int fixtureCount = RecipeLoadingHelper.loadRecipes(world, "examplemod_test", recipeDirectory);
```

To load one fixture, pass its ID separately from its file path:

```java
boolean loaded = RecipeLoadingHelper.loadRecipe(world,
        new ResourceLocation("examplemod_test", "smelting/iron_ingot"), recipeJson);
Assertions.assertTrue(loaded);
```

Here `recipeJson` is a `Path` to a JSON file. Its ID is `examplemod_test:smelting/iron_ingot`; it is not inferred from the file name. Tests can keep fixtures under `src/test/resources/data/<namespace>/recipes/` and load them through the test class loader or by resolving the resource to a `Path`.

## Registering recipe objects

For tests that construct recipes directly in Java, the recipe-backed helpers provide `registerRecipe(world, recipe)` for one recipe and `registerRecipes(world, recipes...)` for a batch. Both register recipes with the test world's recipe manager; existing recipes with other IDs are retained, while a recipe with an already-registered ID is replaced.

| Recipe system | Single registration | Batch registration |
| --- | --- | --- |
| Crafting | `CraftingHelper.registerRecipe` | `CraftingHelper.registerRecipes` |
| Smelting | `FurnaceHelper.registerRecipe` | `FurnaceHelper.registerRecipes` |
| Blasting | `BlastFurnaceHelper.registerRecipe` | `BlastFurnaceHelper.registerRecipes` |
| Campfire cooking | `CampfireHelper.registerRecipe` | `CampfireHelper.registerRecipes` |
| Smoking | `SmokerHelper.registerRecipe` | `SmokerHelper.registerRecipes` |
| Stonecutting | `StonecuttingHelper.registerRecipe` | `StonecuttingHelper.registerRecipes` |

Each helper exposes both registration methods. For example, pass constructed `IRecipe<?>` objects to register one or several furnace recipes:

```java
FurnaceHelper.registerRecipe(world, recipe);
FurnaceHelper.registerRecipes(world, firstRecipe, secondRecipe);
```

`RecipeLoadingHelper` also exposes these registration methods. Use the JSON loading methods instead when a test needs to exercise recipes packaged as data resources or fixture files.

## Testing a vanilla crafting recipe

This example loads vanilla recipes and checks Minecraft's `minecraft:oak_planks` recipe using one oak log. `world` and `player` are the test world and player supplied by the test setup.

```java
@Test
void testOakLogCraftsIntoPlanks() throws IOException
{
    int loaded = RecipeLoadingHelper.loadVanillaRecipes(world);
    Assertions.assertTrue(loaded > 0);

    ItemStack result = CraftingHelper.assertCrafts(player, world, new ItemStack(Items.OAK_PLANKS, 4),
            CraftingGridType.PLAYER_INVENTORY, new ItemStack(Items.OAK_LOG));

    Assertions.assertTrue(ItemStack.areItemStacksEqual(new ItemStack(Items.OAK_PLANKS, 4), result));
}
```

For an isolated test, load only the required JSON recipe instead of the full vanilla set. [`TestCrafting`](../../../src/test/java/com/builtbroken/tests/example/TestCrafting.java) also demonstrates shaped and shapeless recipes, recipes loaded from a test resource, and a multi-step oak-log-to-torch chain. `CraftingHelper` uses Minecraft's standard grid crafting recipe type; a modded custom recipe type needs its own matching helper. Inputs are passed in row-major slot order, with `ItemStack.EMPTY` for empty slots.

## Testing Minecraft processing recipes

Minecraft's station recipes are ordinary recipe JSON with Minecraft recipe-type IDs and item IDs. For example, the following fixture describes the vanilla iron-ore smelting behavior:

```json
{
  "type": "minecraft:smelting",
  "ingredient": {
    "item": "minecraft:iron_ore"
  },
  "result": "minecraft:iron_ingot",
  "experience": 0.7,
  "cookingtime": 200
}
```

In a test, load the fixture before asking `FurnaceHelper` to check the result:

```java
@Test
void testIronOreSmelting() throws IOException
{
    RecipeTestHelper.loadRecipe(world, "smelting_iron_ore");

    ItemStack result = FurnaceHelper.assertSmelts(world, new ItemStack(Items.IRON_INGOT),
            new ItemStack(Items.IRON_ORE));

    Assertions.assertTrue(ItemStack.areItemStacksEqual(new ItemStack(Items.IRON_INGOT), result));
}
```

The repository's example fixture is [`smelting_iron_ore.json`](../../../src/test/resources/data/minecraftjunit_fixtures/recipes/smelting_iron_ore.json), and its test-local `RecipeTestHelper` loads it with the ID `minecraftjunit_fixtures:smelting_iron_ore`. That convenience class is not part of the library; use `RecipeLoadingHelper` or an equivalent test-local resource loader in your own tests.

The same load-then-assert pattern applies to other Minecraft recipe types:

| Minecraft recipe type | Test helper | Example test |
| --- | --- | --- |
| `minecraft:blasting` | `BlastFurnaceHelper.assertBlasts` | [`TestBlastFurnaceHelper`](../../../src/test/java/com/builtbroken/tests/example/TestBlastFurnaceHelper.java) |
| `minecraft:campfire_cooking` | `CampfireHelper.assertCooks` | [`TestCampfireHelper`](../../../src/test/java/com/builtbroken/tests/example/TestCampfireHelper.java) |
| `minecraft:smelting` | `FurnaceHelper.assertSmelts` | [`TestFurnaceHelper`](../../../src/test/java/com/builtbroken/tests/example/TestFurnaceHelper.java) |
| `minecraft:smoking` | `SmokerHelper.assertSmokes` | [`TestSmokerHelper`](../../../src/test/java/com/builtbroken/tests/example/TestSmokerHelper.java) |
| `minecraft:stonecutting` | `StonecuttingHelper.assertCuts` | [`TestStonecuttingHelper`](../../../src/test/java/com/builtbroken/tests/example/TestStonecuttingHelper.java) |

## Crafting and processing guides

- [Crafting grids](crafting-grids.md)
- [Stonecutter](stonecutter.md)
- [Furnace](furnace.md)
- [Blast furnace](blast-furnace.md)
- [Smoker](smoker.md)
- [Campfire](campfire.md)
- [Brewing stand](brewing-stand.md)
- [Anvil](anvil.md)

## API reference

- Loader API: [`RecipeLoadingHelper`](../../../src/main/java/com/builtbroken/mc/testing/junit/helpers/RecipeLoadingHelper.java)
- Crafting API: [`CraftingHelper`](../../../src/main/java/com/builtbroken/mc/testing/junit/helpers/CraftingHelper.java)
- Processing APIs: [`FurnaceHelper`](../../../src/main/java/com/builtbroken/mc/testing/junit/helpers/FurnaceHelper.java), [`BlastFurnaceHelper`](../../../src/main/java/com/builtbroken/mc/testing/junit/helpers/BlastFurnaceHelper.java), [`CampfireHelper`](../../../src/main/java/com/builtbroken/mc/testing/junit/helpers/CampfireHelper.java), [`SmokerHelper`](../../../src/main/java/com/builtbroken/mc/testing/junit/helpers/SmokerHelper.java), and [`StonecuttingHelper`](../../../src/main/java/com/builtbroken/mc/testing/junit/helpers/StonecuttingHelper.java)