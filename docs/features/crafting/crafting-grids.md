# Crafting grids

`CraftingHelper` can exercise recipes in a crafting table, the player inventory, or another supported crafting grid. It expects the recipe to use Minecraft's primary grid-based crafting system; a modded custom recipe registry needs its own helper.

```java
CraftingHelper.assertCrafts(player, world, expectedOutput, CraftingGridType.CRAFTING_TABLE, inputs);
```

For setup and lifecycle examples, see [`TestCrafting`](../../../src/test/java/com/builtbroken/tests/example/TestCrafting.java).

- Helper source: [`CraftingHelper`](../../../src/main/java/com/builtbroken/mc/testing/junit/helpers/CraftingHelper.java)
- [Recipe loading overview](recipes.md)