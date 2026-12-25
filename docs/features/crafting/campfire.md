# Campfire

Use `CampfireHelper` to assert that a campfire input cooks to the expected item.

```java
CampfireHelper.assertCooks(world, new ItemStack(Items.COOKED_COD), new ItemStack(Items.COD));
```

- Helper source: [`CampfireHelper`](../../../src/main/java/com/builtbroken/mc/testing/junit/helpers/CampfireHelper.java)
- Example test: [`TestCampfireHelper`](../../../src/test/java/com/builtbroken/tests/example/TestCampfireHelper.java)
- [Recipe loading overview](recipes.md)