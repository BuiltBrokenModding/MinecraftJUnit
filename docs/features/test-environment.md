# Test environment: `TestManager`, worlds, and players

`TestManager` is the entry point for most tests. It lazily creates and caches a fake dedicated server, fake server worlds, and fake players, and it cleans them up again. Nothing is created until a test asks for it.

Helper source: [`TestManager`](../../src/main/java/com/builtbroken/mc/testing/junit/TestManager.java). Representative tests: [`TestCrafting`](../../src/test/java/com/builtbroken/tests/example/TestCrafting.java) and [`TestManagerPlayers`](../../src/test/java/com/builtbroken/tests/TestManagerPlayers.java).

## Lifecycle

Keep one manager per test class in a static field, clean up after each test, and tear down after the last test:

```java
class TestMyFeature
{
    private static final TestManager testManager = new TestManager("my-feature", Assertions::fail);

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
}
```

| Method | What it does |
| --- | --- |
| `new TestManager(name, errorHandler)` | Creates a manager. `name` is used as the server folder and world name. |
| `getServer()` | Creates the server on first use (registering Minecraft's bootstrap data) and returns it. |
| `getWorld(id)` | Creates and registers the world for a dimension id on first use. |
| `getPlayer(worldId, profile)` | Creates a player in that world on first use. Pass `null` for the default `[UNIT_TESTER]` profile. Players are cached per world and profile. |
| `cleanupBetweenTests()` | Resets and forgets all cached players and unregisters and forgets all cached worlds. The server keeps running. |
| `tearDownTest()` | Runs `cleanupBetweenTests()` and then disposes the server. Call it once at the end. |
| `clearCenterChunk()` | Fills the chunk at x and z 0 to 15 (y 0 to 255) of world 0 with air. |
| `lockToCenterChunk(fail)` | Reports every block placement outside that chunk to `fail`. Call it again after `cleanupBetweenTests()` because it only applies to the current world instance. |

`getWorld()` and `getPlayer()` without arguments still exist but are deprecated; they use world 0 and the default profile.

### The error handler

The second constructor argument receives errors reported by the fake server (for example, when it fails to initialize). Pass `Assertions::fail` with JUnit 5 so server problems fail the test. The handler is stored in the **global** `FakeDedicatedServer.exceptionHandler`, so the most recently created server wins when several managers exist.

### Wrapping worlds and players

`withWorldWrapper(...)` and `withPlayerWrapper(...)` let you wrap each new world or player, for example in a Mockito spy. A wrapper only applies to instances created after it is set, and the wrapped instance is what the manager returns and caches.

### Threading

A manager is not thread-safe. Use a separate manager (with a different name) for each test thread.

## Fake world

`FakeWorldServer` extends Minecraft's `ServerWorld` and is created for you by `getWorld(id)`. Behavior is real for blocks, block entities, entities that are ticked by your own test code, and recipes. The following are stubbed:

* `addEntity` only records the entity so `getEntityByID` can find it. The entity is not added to a chunk and is not ticked; use `EntityTestHelper.tickEntity` to tick it yourself.
* `getPlayers()` always returns an empty list.
* Map data, sounds, world events, block-break progress, and block update notifications are ignored.
* Scheduled block and fluid ticks are never stored.

`FakeWorldServer.setBlockCallback` is called before every `setBlockState`, which is how `lockToCenterChunk` works.

Fake files are written below `FakeWorldServer.baseFolder`, which is relative to the working directory (`run_tests` for Gradle test runs).

## Fake player

`TestPlayer` records instead of sending packets:

* `messages` holds chat messages in the order they were received (oldest first). `pollLastMessage()` removes and returns the text of the **newest** message, or `null`.
* `statsReceived` holds `(stat, amount)` pairs passed to `addStat`.
* `useItem(hand)` runs the held item's right-click behavior.
* `openGui(...)` intentionally does nothing.
* `reset()` returns the player to 0, 0, 0, clears the inventory, armor, and held item, selects hotbar slot 0, and sets the game type to `NOT_SET`. It does not clear `messages` or `statsReceived`. The manager calls it for you in `cleanupBetweenTests()`.

## Command sender

`DummyCommandSender` implements `ICommandSource` for testing commands. It allows every command, receives feedback and errors, and keeps messages in `messages` (also readable with `pollLastMessage()`). Create it with `new DummyCommandSender(testManager)` to bind it to world 0 and the server, or set the public `world`, `server`, and `position` fields yourself.

## Registering blocks and capabilities

* `ModRegistry.registerBlock(block, "modid:name")` registers a block and a `BlockItem`. The name is **not** prefixed with a mod id; pass the full `modid:name`, otherwise the block lands in the `minecraft` namespace. Registering the same name twice in one JVM throws `IllegalArgumentException`.
* `CapabilityUtils.getCapabilityForClass(Class)` returns the capability Forge registered for a class, or `null` if none is registered. It reads Forge's private `providers` map by reflection. `CapabilityUtils.setupCapability(...)` runs a registration call and passes the result to a setter.

## Reflection helpers

`ReflectionHelpers` reads and writes private or static final fields: `getPrivateField`, `setPrivateField`, `setStaticField`, and `removeFinal`. The final-removal trick edits `Field.modifiers`, which works on Java 8 (this project's target) but not on Java 12 and newer. Use these helpers only in tests.
