# Stonecutter

Use `StonecuttingHelper` to check a stonecutting recipe against the expected result. Load the recipe into the test world before asserting it; see the [recipe loading overview](recipes.md).

```java
StonecuttingHelper.assertCuts(world, new ItemStack(Items.STONE_BRICKS), new ItemStack(Items.STONE));
```

- Helper source: [`StonecuttingHelper`](../../../src/main/java/com/builtbroken/mc/testing/junit/helpers/StonecuttingHelper.java)
- Example test: [`TestStonecuttingHelper`](../../../src/test/java/com/builtbroken/tests/example/TestStonecuttingHelper.java)