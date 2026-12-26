# Crafting grids

`CraftingHelper` exercises recipes in a crafting grid. It expects the recipe to use Minecraft's primary grid-based crafting system (`IRecipeType.CRAFTING`); a modded custom recipe registry needs its own helper.

## Grid types

`CraftingGridType` defines the two vanilla grids:

| Constant | Size |
| --- | --- |
| `CRAFTING_TABLE` | 3×3 |
| `PLAYER_INVENTORY` | 2×2 |

```java
CraftingHelper.assertCrafts(player, world, expectedOutput, CraftingGridType.CRAFTING_TABLE, inputs);
```

Inputs are placed in row-major slot order, so in a 3×3 grid the first three stacks fill the top row. Use `ItemStack.EMPTY` for empty slots. You may pass fewer inputs than there are slots; the remaining slots stay empty. The helper copies every input, so your stacks are not modified.

## Custom grid sizes

To check a recipe against a different grid shape, use the overload that takes a width and height:

```java
CraftingHelper.assertCrafts(player, world, expectedOutput, CraftingGridType.CRAFTING_TABLE, 4, 4, inputs);
```

The grid type is still required and appears in the failure message, but the width and height you pass decide the grid shape. Both must be positive, and `inputs` must not contain more stacks than `width * height`; otherwise an `IllegalArgumentException` is thrown.

## Failures

`assertCrafts` throws `AssertionError` when no crafting recipe matches the inputs, or when the matching recipe produces a different stack than expected. Missing arguments throw `NullPointerException`.

## More

For setup and lifecycle examples, see [`TestCrafting`](../../../src/test/java/com/builtbroken/tests/example/TestCrafting.java) and the [test environment guide](../test-environment.md).

- Helper source: [`CraftingHelper`](../../../src/main/java/com/builtbroken/mc/testing/junit/helpers/CraftingHelper.java)
- [Recipe loading overview](recipes.md)
