# Brewing stand

`PotionHelper` checks a brewing conversion by comparing the expected potion with the result of combining an input potion and ingredient. For vanilla conversions, call:

```java
PotionHelper.assertBrews(expectedPotion, inputPotion, ingredient);
```

To test a custom Forge brewing conversion, register an `IBrewingRecipe` before asserting its output. Unlike the world-scoped crafting and processing helpers, brewing recipes are added to Forge's brewing registry, and registration returns whether the recipe was accepted:

```java
BrewingRecipe recipe = new BrewingRecipe(Ingredient.fromStacks(inputPotion), Ingredient.fromStacks(ingredient),
        expectedPotion);
Assertions.assertTrue(PotionHelper.registerRecipe(recipe));
PotionHelper.assertBrews(expectedPotion, inputPotion, ingredient);
```

`PotionHelper.assertBrews` checks the Forge brewing registry first and falls back to vanilla brewing conversions.

- Helper source: [`PotionHelper`](../../../src/main/java/com/builtbroken/mc/testing/junit/helpers/PotionHelper.java)
- Example test: [`TestPotionHelper`](../../../src/test/java/com/builtbroken/tests/example/TestPotionHelper.java)