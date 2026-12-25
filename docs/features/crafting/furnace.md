# Furnace

Use `FurnaceHelper` to assert that a furnace input smelts to the expected item.

```java
FurnaceHelper.assertSmelts(world, new ItemStack(Items.IRON_INGOT), new ItemStack(Items.IRON_ORE));
```

- Helper source: [`FurnaceHelper`](../../../src/main/java/com/builtbroken/mc/testing/junit/helpers/FurnaceHelper.java)
- Example test: [`TestFurnaceHelper`](../../../src/test/java/com/builtbroken/tests/example/TestFurnaceHelper.java)
- [Recipe loading overview](recipes.md)