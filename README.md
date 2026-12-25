# Built Broken Modding TestKit

**NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.**

Built Broken's testing utilities and helpers for Minecraft mod workspaces.



## Publishing and consuming

The Maven coordinates are `com.builtbroken.modding.mc:testkit-forge:1.5.0`. Publish to the local Maven cache for development with:

```powershell
.\gradlew.bat publishToMavenLocal
```

To publish to a hosted Maven repository, provide its deployment URL and, if required, credentials through environment variables, then run `publish`:

```powershell
$env:MAVEN_REPOSITORY_URL = 'https://your-maven-repository/repository/releases'
$env:MAVEN_USERNAME = 'your-username'
$env:MAVEN_PASSWORD = 'your-password'
.\gradlew.bat publish
```

The URL and credentials can alternatively be supplied as Gradle properties `mavenUrl`, `mavenUsername`, and `mavenPassword`. Keep credentials out of the project files. The published main artifact is the Forge-reobfuscated JAR, with source and Javadoc JARs attached; deobfuscated and forgelib variants remain available as build artifacts but are not Maven publications.

A ForgeGradle consumer can resolve a local publication as a test dependency like this (replace `mavenLocal()` with the hosted repository where the artifact is published):

```groovy
repositories {
    maven { url = 'https://maven.minecraftforge.net/' }
    mavenLocal()
}

dependencies {
    testImplementation fg.deobf('com.builtbroken.modding.mc:testkit-forge:1.5.0')
}
```

## Loading recipe JSON in tests

Fake worlds do not load data-pack recipes automatically. `RecipeLoadingHelper` provides opt-in loading for vanilla resources, an individual JSON file, or all recipes under a mod's `data/<namespace>/recipes` resource directory. Recipes are parsed with Minecraft's registered recipe serializers and Forge conditions before they are added to the world's recipe manager.

```java
RecipeLoadingHelper.loadVanillaRecipes(world);

RecipeLoadingHelper.loadRecipe(world, new ResourceLocation("examplemod", "recipes/example"), recipeFile);

RecipeLoadingHelper.loadRecipes(world, ExampleMod.class, "examplemod");
// Or load a filesystem recipes directory directly:
RecipeLoadingHelper.loadRecipes(world, "examplemod", recipesDirectory);

CraftingHelper.assertCrafts(player, world, expectedOutput, CraftingGridType.CRAFTING_TABLE, inputs);
StonecuttingHelper.assertCuts(world, expectedStoneBricks, stoneInput);
PotionHelper.assertBrews(expectedPotion, inputPotion, ingredient);
AnvilHelper.assertRepairs(player, expectedOutput, damagedItem, repairMaterial);
AnvilHelper.assertRenames(player, namedItem, inputItem, "My Item");
```

Load the mod and register its recipe serializers before loading its recipes. The package form searches the selected class's class loader for `data/<namespace>/recipes` resources in folders and JARs.

## Testing container interactions

`ContainerTestHelper` supports server-side slot setup and assertions, repeated slot checks after a caller-supplied tick action, and shift-click simulation through the container's quick-move path. Slot indices and expected transfer destinations remain specific to the container under test; verify the affected source and destination slots with `assertSlot` after `shiftClick`. This does not automate rendered client screens.

```java
ContainerTestHelper.setSlot(container, 0, inputStack);
ContainerTestHelper.assertSlotAfterTicks(container, 0, expectedStack, 20, () -> tile.tick());
ContainerTestHelper.shiftClick(container, player, 0);
ContainerTestHelper.assertSlot(container, 0, ItemStack.EMPTY);
ContainerTestHelper.assertSlot(container, destinationSlot, expectedStack);
```

### Testing inventory screens without launching the client

`InventoryScreenTestHelper` provides reusable slot-coordinate assertions, a schematic renderer, and pixel assertions for inventory-style containers. `TestFurnaceUi` demonstrates it with furnace, dispenser, three-row chest, and smoker layouts, then checks furnace item insertion rules and an item-name tooltip in an in-memory Java2D pixel buffer:

```powershell
.\gradlew.bat test --tests com.builtbroken.tests.example.TestFurnaceUi
```

The pixel buffer is only a simulation built from the container's slot data and the stack's display name. It does not render `FurnaceScreen`, `DispenserScreen`, `ChestScreen`, or `SmokerScreen`; it does not load their textures, run Minecraft's item/font tooltip rendering, or exercise OpenGL. Validating actual client visuals requires an initialized client rendering context. Repository agents can optionally use Minecraft Mod MCP to compare mocked behavior with the corresponding behavior in a real client; see `AGENTS.md` for local setup guidance.
