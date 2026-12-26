# Getting started

Built Broken Modding TestKit is a Java test utility library for Minecraft Forge 1.14.4 mod workspaces. Its Maven coordinates are `com.builtbroken.modding.mc:testkit-forge:<version>`. The current release version is the `version` value in [`gradle.properties`](../gradle.properties); see the [change log](../CHANGELOG.md) for what each version added.

The published POM intentionally omits ForgeGradle's workspace-mapped Forge dependency; consuming projects must provide a compatible Forge 1.14.4 development environment.

## Requirements

* Java 8. Minecraft 1.14.4 with ForgeGradle 3 requires Gradle 4.10.3 to run on a Java 8 JDK.
* A Forge 1.14.4 mod workspace that uses ForgeGradle (`fg.deobf` is used to remap the dependency).
* JUnit 5. The library does not bring a test framework with it, and its error handler is designed for `Assertions::fail`.
* Mockito is optional. It is only needed if you want to wrap worlds or players in spies with `TestManager.withWorldWrapper` or `withPlayerWrapper`.

You do not need your own access transformer for the library. The jar declares its access transformer (`MJU_at.cfg`) in its manifest through the `FMLAT` attribute, and Forge applies it when the jar is on the classpath.

## Adding the library

```groovy
repositories {
    // Keep your existing repositories here.

    mavenCentral() // Add mavenLocal() before this when testing a local publication.
}

dependencies {
    testImplementation fg.deobf('com.builtbroken.modding.mc:testkit-forge:<version>')

    testImplementation 'org.junit.jupiter:junit-jupiter-api:5.8.2'
    testImplementation 'org.junit.jupiter:junit-jupiter-params:5.8.2'
    testRuntimeOnly 'org.junit.jupiter:junit-jupiter-engine:5.8.2'
}

test {
    useJUnitPlatform()
}
```

Replace `<version>` with the release you want, for example the version shown in `gradle.properties`.

## Your first test

Each test class normally owns one `TestManager`. It creates the fake server, worlds, and players the first time a test asks for them, and cleans them up afterwards:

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

* `cleanupBetweenTests()` resets players and discards worlds after each test while keeping the server running.
* `tearDownTest()` additionally disposes the server and should be called once after the last test.
* `Assertions::fail` is passed as the error handler so that failures inside the fake server fail the test instead of being swallowed.

The [test environment guide](features/test-environment.md) explains the lifecycle, the fake world and player, and the stubbed behavior in detail. For complete working tests, see [`TestCrafting`](../src/test/java/com/builtbroken/tests/example/TestCrafting.java) and the [recipe testing guide](features/crafting/recipes.md).

## Running tests

Gradle's `test` task runs the JUnit Platform. The fake server and worlds write files relative to the test working directory; this project runs tests in `run_tests`, which is configured in its `build.gradle`. Configure `test { workingDir = ... }` in your own project if you want those files out of your project root.

Run the tests with the Java 8 JDK:

```powershell
.\gradlew.bat test
```

## Publish locally

Publish to the local Maven cache during development:

```powershell
.\gradlew.bat publishToMavenLocal
```

To publish a local development snapshot instead, add the `snapshot` project property:

```powershell
.\gradlew.bat publishToMavenLocal -Psnapshot=true
```

Each invocation creates a distinct, sortable UTC-timestamped SemVer prerelease version, such as `<version>-SNAPSHOT.20261225T084712123`. Copy the exact version printed as `Snapshot version` into the consuming project's dependency so it imports that specific local build:

```groovy
testImplementation fg.deobf('com.builtbroken.modding.mc:testkit-forge:<version>-SNAPSHOT.20261225T084712123')
```

Normal builds continue to use the release version from `gradle.properties`; pass `-Psnapshot=false` to explicitly disable snapshot mode.

## Publish to a hosted Maven repository

```powershell
$env:MAVEN_REPOSITORY_URL = 'https://your-maven-repository/repository/releases'
$env:MAVEN_USERNAME = 'your-username'
$env:MAVEN_PASSWORD = 'your-password'
.\gradlew.bat publish
```

Release versions are signed when published; see [signing and verification](developer-signing.md). Snapshot versions are not signed.

The publication includes the main jar, a sources jar, and a Javadoc jar.
