# World, entity, dispenser, and loot-table helpers

These helpers cover behavior that is not tied to a single recipe station. All of them live in `com.builtbroken.mc.testing.junit.helpers` and are static utility classes. Most examples assume a `world` and `player` created by [`TestManager`](test-environment.md).

## Block volumes and ticks: `WorldTestHelper`

[`WorldTestHelper`](../../src/main/java/com/builtbroken/mc/testing/junit/helpers/WorldTestHelper.java), tested by [`TestWorldTestHelper`](../../src/test/java/com/builtbroken/mc/testing/junit/helpers/TestWorldTestHelper.java).

* `fillBlockVolume(world, state, cornerA, cornerB)` fills every position in the inclusive volume between two corners, in any order.
* `assertBlockStateAfterTicks(world, pos, expectedState, tickCount, tickAction)` runs `tickAction` `tickCount` times and then asserts the block state, throwing `AssertionError` on a mismatch. A negative tick count throws `IllegalArgumentException`. The fake world does not tick by itself, so pass the action that advances your scenario, for example a method reference to the thing being ticked such as `tnt::tick`. [`TestTntWorld`](../../src/test/java/com/builtbroken/tests/example/TestTntWorld.java) does exactly that, and [`TestSheepWandering`](../../src/test/java/com/builtbroken/tests/example/TestSheepWandering.java) uses `fillBlockVolume` to build a grass pad.

## Ticking entities: `EntityTestHelper`

[`EntityTestHelper`](../../src/main/java/com/builtbroken/mc/testing/junit/helpers/EntityTestHelper.java) provides `tickEntity(entity, tickCount)`, which calls the entity's `tick()` the given number of times. Entities added with `world.addEntity` are only recorded by the fake world, so tick them with this helper. A negative tick count is rejected with an `assert`, so it raises `AssertionError` only when assertions are enabled. Examples: [`TestSheepWandering`](../../src/test/java/com/builtbroken/tests/example/TestSheepWandering.java) and [`TestEntityTestHelper`](../../src/test/java/com/builtbroken/mc/testing/junit/helpers/TestEntityTestHelper.java).

## Entity AI goals: `EntityBrainTestHelper`

[`EntityBrainTestHelper.retainGoals(selector, filter)`](../../src/main/java/com/builtbroken/mc/testing/junit/helpers/EntityBrainTestHelper.java) removes every goal from a `GoalSelector` that does not match the filter and returns the goals that remain. Use it to isolate one behavior, such as wandering, from the rest of an entity's AI. It reads the selector's private `goals` field by reflection, so it depends on Minecraft's internal field name. Examples: [`TestSheepWandering`](../../src/test/java/com/builtbroken/tests/example/TestSheepWandering.java) keeps only the sheep's `WaterAvoidingRandomWalkingGoal`, and [`TestEntityBrainTestHelper`](../../src/test/java/com/builtbroken/mc/testing/junit/helpers/TestEntityBrainTestHelper.java) covers the helper itself.

## Dispensers: `DispenserHelper`

[`DispenserHelper.assertDispenses`](../../src/main/java/com/builtbroken/mc/testing/junit/helpers/DispenserHelper.java) invokes an `IDispenseItemBehavior` with a copy of the input stack and asserts that the returned stack equals the expected output. Pass either a world and position, or a ready-made `IBlockSource`. The input stack you pass is not modified. Example: [`TestDispenserHelper`](../../src/test/java/com/builtbroken/tests/example/TestDispenserHelper.java).

## Loot tables: `LootTableLoadingHelper`

[`LootTableLoadingHelper`](../../src/main/java/com/builtbroken/mc/testing/junit/helpers/LootTableLoadingHelper.java) loads loot table JSON into a server's loot table manager:

* `loadVanillaLootTables(server)` loads all vanilla loot tables.
* `loadLootTables(server, resourcePackRoot)` loads the tables below `data/<namespace>/loot_tables` in a pack folder, without vanilla tables. It throws `IOException` if the pack cannot be read.

Both return the number of loaded tables, not counting the built-in empty table. Argument validation uses Java `assert`, so invalid arguments raise `AssertionError` only when assertions are enabled; Gradle's `test` task enables them by default. Example: [`TestLootTableLoadingHelper`](../../src/test/java/com/builtbroken/tests/helpers/TestLootTableLoadingHelper.java).

## Other examples

[`TestFishingMechanics`](../../src/test/java/com/builtbroken/tests/example/TestFishingMechanics.java) loads a loot table from test resources and uses it with a fishing rod. [`TestHopper`](../../src/test/java/com/builtbroken/tests/example/TestHopper.java) and [`TestSpawning`](../../src/test/java/com/builtbroken/tests/example/TestSpawning.java) are further end-to-end examples that use `TestManager` directly.
