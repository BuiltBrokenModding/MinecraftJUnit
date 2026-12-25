# Documentation

This documentation is organized around common tasks when writing tests for Minecraft mod workspaces. Each feature entry links to its guide, helper source, and an executable test example. The catalog currently covers the usage guides migrated from the README; it is not an exhaustive inventory of every helper in the library.

## Getting started

- [Set up a consumer, publish locally, or publish to a Maven repository](getting-started.md)

## Feature catalog

| Feature | Status | Guide | Helper source | Representative test |
| --- | --- | --- | --- | --- |
| Loading and exercising recipes | Available | [Recipe testing](features/crafting/recipes.md) | [`RecipeLoadingHelper`](../src/main/java/com/builtbroken/mc/testing/junit/helpers/RecipeLoadingHelper.java) | [`TestCrafting`](../src/test/java/com/builtbroken/tests/example/TestCrafting.java) |
| Container slot and transfer checks | Available | [Container interactions](features/container-interactions.md) | [`ContainerTestHelper`](../src/main/java/com/builtbroken/mc/testing/junit/helpers/ContainerTestHelper.java) | [`TestContainerTestHelper`](../src/test/java/com/builtbroken/mc/testing/junit/helpers/TestContainerTestHelper.java) |
| Inventory layout and schematic pixel checks | Test-only example | [Inventory-screen checks](features/inventory-screens.md) | [`InventoryScreenTestHelper`](../src/test/java/com/builtbroken/mc/testing/junit/helpers/InventoryScreenTestHelper.java) | [`TestFurnaceUi`](../src/test/java/com/builtbroken/tests/example/TestFurnaceUi.java) |
