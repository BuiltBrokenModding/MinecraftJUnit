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

## Asserting

Each vanilla tile with some form of item mutation has a dedicated helper. Most are simple input(s) to output(s). With a few having extra specific helpers depending on the tile's complexity.

### Crafting Grids

This applies to crafting table 3x3, player inventory 2x2, and in general any size of crafting grid. The assumption is the recipe is registered with the primary grid based crafting. So some modded custom registries would need their own helpers.

```java
CraftingHelper.assertCrafts(player, world, expectedOutput, CraftingGridType.CRAFTING_TABLE, inputs);
```

### Stone Cutter

```java
StonecuttingHelper.assertCuts(world, expectedStoneBricks, stoneInput);
```

### Coal Furnace

```java
FurnaceHelper.assertSmelts(world, new ItemStack(Items.IRON_INGOT), new ItemStack(Items.IRON_ORE));
```

### Blast Furnace

```java
BlastFurnaceHelper.assertBlasts(world, new ItemStack(Items.GOLD_INGOT), new ItemStack(Items.GOLD_ORE));
```

### Smoker

```java
SmokerHelper.assertSmokes(world, new ItemStack(Items.COOKED_COD), new ItemStack(Items.COD));
```

### Campfire

```java
CampfireHelper.assertCooks(world, new ItemStack(Items.COOKED_COD), new ItemStack(Items.COD));
```

### Brewing Stand

```java
PotionHelper.assertBrews(expectedPotion, inputPotion, ingredient);
```

### Anvil

Anvil isn't a recipe driven crafting system. So these helpers act more as an item mutation check. Grouped with recipes purely out of convince.

```java
AnvilHelper.assertRepairs(player, expectedOutput, damagedItem, repairMaterial);
AnvilHelper.assertRenames(player, namedItem, inputItem, "My Item");
```

## Examples and API

- API source: [`RecipeLoadingHelper`](../../src/main/java/com/builtbroken/mc/testing/junit/helpers/RecipeLoadingHelper.java)
- Recipe loading and crafting: [`TestCrafting`](../../src/test/java/com/builtbroken/tests/example/TestCrafting.java)
- Stonecutting: [`TestStonecuttingHelper`](../../src/test/java/com/builtbroken/tests/example/TestStonecuttingHelper.java)
- Furnace smelting: [`TestFurnaceHelper`](../../src/test/java/com/builtbroken/tests/example/TestFurnaceHelper.java)
- Blast furnace: [`TestBlastFurnaceHelper`](../../src/test/java/com/builtbroken/tests/example/TestBlastFurnaceHelper.java)
- Smoker: [`TestSmokerHelper`](../../src/test/java/com/builtbroken/tests/example/TestSmokerHelper.java)
- Campfire: [`TestCampfireHelper`](../../src/test/java/com/builtbroken/tests/example/TestCampfireHelper.java)
- Brewing: [`TestPotionHelper`](../../src/test/java/com/builtbroken/tests/example/TestPotionHelper.java)
- Repair and renaming: [`TestAnvilHelper`](../../src/test/java/com/builtbroken/tests/example/TestAnvilHelper.java)
