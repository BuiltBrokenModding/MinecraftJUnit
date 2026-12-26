
# Change Log

Record of version changes for developers

## 1.6.0 - Dec 25th, 2026

Breaking change for previous versions: the library now targets Minecraft 1.14.4 with Forge, and the artifact was renamed.

* Changed: Migrated the library and its tests to Minecraft 1.14.4 (ForgeGradle 3, Java 8)
* Changed: Project and artifact renamed to `testkit-forge` (`com.builtbroken.modding.mc`), with the Minecraft version included in the artifact name
* Added: Maven publishing of signed artifacts (see `docs/developer-signing.md`)
* Added: `CraftingHelper` for asserting crafting-table and player-inventory recipes
* Added: `RecipeLoadingHelper` for loading vanilla and datapack recipes and registering test recipes
* Added: Recipe helpers for furnaces, blast furnaces, smokers, campfires, stonecutters, anvils and brewing stands
* Added: `DispenserHelper` for testing dispenser behavior
* Added: `LootTableLoadingHelper` for loading vanilla and datapack loot tables
* Added: `EntityTestHelper` and `EntityBrainTestHelper` for ticking entities and inspecting brain logic
* Added: `WorldTestHelper` for asserting block state after world ticks
* Added: `ContainerTestHelper` for server-side container interaction tests
* Added: `TestPlayer.useItem(Hand)`
* Added: Entity lookup by id in the fake world, and a recipe manager that persists inside the fake world
* Added: Test-only `InventoryScreenTestHelper` example for inventory layout and pixel checks (it does not render Minecraft screens and is not part of the published jar)
* Added: Spotless formatting, PMD static analysis and Lombok for development of the library
* Added: Usage guides in the `docs` folder

## 1.5.0 - May 21st, 2023

* Added: Multi-world and multi-player support in `TestManager`; use `getWorld(int)` and `getPlayer(int, GameProfile)`
* Deprecated: `TestManager.getWorld()` and `TestManager.getPlayer()`

## 1.4.0 - May 21st, 2022

* Added: Additional jar types (for example sources) alongside the main jar
* Changed: Updated Gradle and mappings
* Removed: Outdated Maven publishing information

## 1.3.2 - Jan 12th, 2020

* Fixed: Player not clearing between tests

## 1.3.1 - Jan 6th, 2020

* Added: pollLastMessage() to DummyCommandSender to get text version of chat
* Added: message queue to TestPlayer
* Added: stat queue to TestPlayer
* Removed: Exception throwing mechanic for chat messages in TestPlayer
* Removed: Exception throwing mechanic for UI open in TestPlayer (will replace later)

## 1.3.0 - Jan 3rd, 2020

Breaking change for previous versions

* Removed: Any calls to junit lib not inside a unit test
* Removed: test prefabs due to lack of usage and dep on junit
* Removed: Temp file creation in dedicated server due to crashes while creating the server (inconsistent)
* Added: Error handler to dedicated server to allow redirecting errors to unit test fail calls
* Changed: TestManager to require error handler 'Assertions::fail' for junit 5

## 1.2.0 - Jan 3rd, 2020

* Added: Reflection helper for removing final
* Added: Reflection helper for setting private fields
* Added: Reflection helper for setting static final fields
* Added: DummyCommandSender for testing commands
* Changed: Dedicated fake server to use temp files for property files

## 1.1.1 - Jan 2nd, 2020

* Fixed: World not cleaning up entities and other data between tests
* Changed: cleanupBetweenTests() to nuke the world when called instead of clearing a single chunk

## 1.1.0 - Dec 31, 2019

* Added: Test Manager to control world, server, and player init
* Added: Helpers to clear center chunk
* Added: Helpers to lock test to center chunk

## 1.0.0 - Dec 30, 2019

* Changed: From Junit4 to Junit5
* Changed: To support Minecraft 1.12
* Removed: Launcher init
* Removed: RunWith system

## Before

* Not making change logs for old versions, PR if you care
