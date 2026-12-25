# Getting started

Built Broken Modding TestKit is a Java test utility library for Minecraft Forge 1.14.4 mod workspaces. Its Maven coordinates are `com.builtbroken.modding.mc:testkit-forge:1.6.0`.

The published POM intentionally omits ForgeGradle's workspace-mapped Forge dependency; consuming projects must provide a compatible Forge 1.14.4 development environment.

## Adding the library


```groovy
repositories {
    //... existing repos...
    
    mavenCentral() // Add mavenLocal() before this when testing a local publication.
}

dependencies {
    testImplementation fg.deobf('com.builtbroken.modding.mc:testkit-forge:1.6.0')
}
```

For a complete working test and its `TestManager` lifecycle, see [`TestCrafting`](../src/test/java/com/builtbroken/tests/example/TestCrafting.java) and the [recipe testing guide](features/crafting/recipes.md).

## Publish locally

Publish to the local Maven cache during development:

```powershell
.\gradlew.bat publishToMavenLocal
```

To publish a local development snapshot instead, add the `snapshot` project property:

```powershell
.\gradlew.bat publishToMavenLocal -Psnapshot=true
```

Each invocation creates a distinct, sortable UTC-timestamped SemVer prerelease version, such as `1.6.0-SNAPSHOT.20261225T084712123`. Copy the exact version printed as `Snapshot version` into the consuming project's dependency so it imports that specific local build:

```groovy
testImplementation fg.deobf('com.builtbroken.modding.mc:testkit-forge:1.6.0-SNAPSHOT.20261225T084712123')
```

Normal builds continue to use the release version from `gradle.properties`; pass `-Psnapshot=false` to explicitly disable snapshot mode.

## Publish to a hosted Maven repository

```powershell
$env:MAVEN_REPOSITORY_URL = 'https://your-maven-repository/repository/releases'
$env:MAVEN_USERNAME = 'your-username'
$env:MAVEN_PASSWORD = 'your-password'
.\gradlew.bat publish
```
