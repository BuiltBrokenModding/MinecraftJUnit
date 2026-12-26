# Built Broken Modding TestKit

**NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.**

Built Broken's testing utilities and helpers for Minecraft mod workspaces targeting Minecraft Forge 1.14.4. The library lets you write plain JUnit 5 tests for mod logic without launching the game: it provides a fake dedicated server, fake server worlds, a fake player, and assertion helpers for recipes, containers, loot tables, dispensers, and entities.

## What it provides

* `TestManager`: creates and cleans up the fake server, worlds, and players for a test class.
* Recipe helpers: crafting grids, furnaces, blast furnaces, smokers, campfires, stonecutters, anvils, and brewing stands, plus loading vanilla and datapack recipes.
* `ContainerTestHelper`: slot and shift-click assertions for server-side containers.
* `WorldTestHelper`, `EntityTestHelper`, `EntityBrainTestHelper`, `DispenserHelper`, and `LootTableLoadingHelper` for world, entity, dispenser, and loot-table behavior.
* `DummyCommandSender`, `ModRegistry`, `CapabilityUtils`, and `ReflectionHelpers` for commands, registration, capabilities, and private-field access.

## Requirements

* Java 8 for Gradle and for compiled code (Minecraft 1.14.4 with ForgeGradle 3 and Gradle 4.10.3)
* A Forge 1.14.4 development workspace; the published POM does not bring in Forge
* JUnit 5 (the tests use `Assertions::fail` as the server error handler)

## Quick example

```java
class TestMyRecipes
{
    private static final TestManager testManager = new TestManager("my-recipes", Assertions::fail);

    private ServerWorld world;
    private TestPlayer player;

    @BeforeEach
    void setUp()
    {
        world = testManager.getWorld(0);
        player = testManager.getPlayer(0, null);
    }

    @AfterEach
    void cleanup()
    {
        testManager.cleanupBetweenTests();
    }

    @AfterAll
    static void tearDown()
    {
        testManager.tearDownTest();
    }

    @Test
    void sticksCraftFromPlanks() throws IOException
    {
        RecipeLoadingHelper.loadVanillaRecipes(world);
        CraftingHelper.assertCrafts(player, world, new ItemStack(Items.STICK, 4), CraftingGridType.CRAFTING_TABLE,
                new ItemStack(Items.OAK_PLANKS), ItemStack.EMPTY, ItemStack.EMPTY, new ItemStack(Items.OAK_PLANKS));
    }
}
```

See the [getting-started guide](docs/getting-started.md) for dependency setup and the [documentation guide map](docs/index.md) for everything else.

## Documentation

- [Documentation guide map](docs/index.md)
- [Getting started, publishing, and consuming](docs/getting-started.md)
- [Test environment: `TestManager`, worlds, and players](docs/features/test-environment.md)
- [Recipe testing](docs/features/crafting/recipes.md)
- [Container interactions](docs/features/container-interactions.md)
- [World, entity, dispenser, and loot-table helpers](docs/features/world-entity-and-loot-helpers.md)
- [Inventory-screen checks](docs/features/inventory-screens.md)
- [Verifying signed releases](docs/developer-signing.md)
- [Change log](CHANGELOG.md)
- [Contributor and agent guidance](AGENTS.md)

## Building the library

Run Gradle with a Java 8 JDK from the repository root:

```powershell
.\gradlew.bat build
.\gradlew.bat test
```

See [`AGENTS.md`](AGENTS.md) for Java 8 setup, formatting (Spotless), and static analysis (PMD).
