# Smoker

Use `SmokerHelper` to assert that a smoker input cooks to the expected item.

```java
SmokerHelper.assertSmokes(world, new ItemStack(Items.COOKED_COD), new ItemStack(Items.COD));
```

- Helper source: [`SmokerHelper`](../../../src/main/java/com/builtbroken/mc/testing/junit/helpers/SmokerHelper.java)
- Example test: [`TestSmokerHelper`](../../../src/test/java/com/builtbroken/tests/example/TestSmokerHelper.java)
- [Recipe loading overview](recipes.md)