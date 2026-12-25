# AGENTS.md

This file provides guidance for AI coding agents working in this repository.

## Project Info

* **Project**: BuiltBroken MC Mod TestKit, a Java library of test utilities for writing JUnit tests in Minecraft mod workspaces (see `README.md`).
* **Build system**: Gradle with ForgeGradle; use the repository's `gradlew` or `gradlew.bat` wrapper.
* **Minecraft/Forge dependencies and Java compatibility**: declared in `build.gradle`; consult it rather than duplicating version values in documentation.
* **Project name**: declared in `settings.gradle`.
* **Version and artifact metadata**: see `gradle.properties` and the Gradle configuration in `build.gradle`.
* **Source layout**: library code is in `src/main/java`; tests are in `src/test/java`.

## Common Commands

Minecraft 1.14.4 uses ForgeGradle 3 with Gradle 4.10.3; run Gradle itself with a Java 8 JDK. Setting `sourceCompatibility` and `targetCompatibility` in `build.gradle` controls compiled bytecode and does not select Gradle's runtime JVM. On Windows, `gradlew.bat` validates `JAVA8_HOME` and `JAVA_HOME`, then searches common JDK installation locations for Java 8, so new PowerShell sessions do not depend on session-only configuration.

If Java 8 is installed in a non-standard location, set `JAVA8_HOME` to its JDK directory (or set `JAVA_HOME` to Java 8) before running Gradle:

```powershell
$env:JAVA8_HOME = '<path-to-jdk-8>'
```

Verify the wrapper is using Java 8 with `.\gradlew.bat --version`; the `JVM` line should report `1.8`. Then run these commands from the repository root in that same PowerShell session:

* Build: `.\gradlew.bat build`
* Run tests: `.\gradlew.bat test`

Gradle's test task uses JUnit Platform and runs with `run_tests` as its working directory; this is configured in `build.gradle`. ForgeGradle client and server runs are also configured there for manual runtime verification when needed.

## Optional in-game checks with Minecraft Mod MCP

Minecraft Mod MCP can optionally help an agent compare behavior exercised by mocked tests with what happens in the real Minecraft client, or inspect UI/rendering that the mocks do not cover. Treat it as a guided manual cross-check, not an automated JUnit test or a replacement for the mock-based test suite; use a disposable world for experiments.

The local Junie MCP configuration at `.junie/mcp/mcp.json` starts the pinned `minecraft-mod-mcp` bridge. For the Forge 1.14.4 development client, install the matching [v0.4.40 Forge mod JAR](https://github.com/langyo/minecraft-mod-mcp/releases/download/v0.4.40/minecraft-mcp-1.14.4-forge-v0.4.40.jar) in the ignored `run/mods` directory. Its SHA-256 is `d7f44c8f14e66b5e316429c273a426f4ddb300957b6492dd93cfd53bf9b43ec0`.

Launch the client with MCP control explicitly enabled for that run:

```powershell
.\gradlew.bat runClient -PmcpRemoteControl=true
```

This opt-in enables remote control and Windows background input only for that client launch. After configuring the MCP server, reload or restart the Junie session so its tools become available, then connect to the running game. Keep in-game observations distinct from mock-test results and report any manual setup or interaction blockers.

## Java Formatting and Commit Hook

Run Spotless before committing Java changes. Use `.\gradlew.bat spotlessApply` to format Java sources and `.\gradlew.bat spotlessCheck` to check the full source tree. The repository's pre-commit hook checks only staged Java files; enable it once per clone with:

```powershell
git config core.hooksPath .githooks
```

The hook requires staged Java files to have no additional unstaged edits, so it checks the exact content that will be committed. If it reports a formatting violation, run `.\gradlew.bat spotlessApply -PspotlessFiles=path/to/File.java` and stage the formatted file again. The selective target uses Spotless 4.5.1's deprecated `spotlessFiles` property, so revisit the targeting mechanism if the plugin is upgraded. On platforms that require executable hook scripts, run `chmod +x .githooks/pre-commit` from Git Bash.

## PMD Static Analysis

Run the configured PMD checks with `.\gradlew.bat pmdMain pmdTest` or as part of `.\gradlew.bat check`. Address findings from the configured `errorprone` and `bestpractices` rulesets and the custom Lombok rules in `config/pmd/lombok-rules.xml` when changing Java code. Review each finding in context rather than applying a mechanical fix: framework overrides may require otherwise-unused parameters, test fixtures may intentionally repeat values, and resource, reflection, or exception handling must preserve the code's intended lifecycle and behavior. If a finding is intentional, use only a narrowly scoped, justified suppression.

Prefer Lombok constructor annotations over manually written empty no-argument constructors. For static utility classes, use `@NoArgsConstructor(access = AccessLevel.PRIVATE)`; do not add an explicit empty private constructor. Avoid introducing PMD violations; when touching code with an existing finding, fix it or document a narrowly scoped justification. Run the relevant PMD task(s) during validation.

## Development Workflow: Test-Driven Development (TDD)

For code changes (bug fixes and new features):

1. Write or update a failing test that reproduces the bug or specifies the new behavior.
2. Run the test and confirm it fails for the expected reason.
3. Implement the minimal change required to make the test pass.
4. Run the relevant tests again and confirm they pass.
5. Refactor if needed, keeping tests green.

Skip tests only when they are genuinely impractical (for example, pure documentation changes), and record the reason in the work log.

## User-Specific / Local Instructions

Check `.scratch/USER_NOTES.md` at the start of a session if it exists. It may contain local instructions that should not be committed; do not put credentials or secrets there.

## Work Logging: `.scratch/ai-work-log`

`.scratch/` is a local-only working directory. Keep its contents out of project commits. It may hold local notes and other ad-hoc outputs; `.scratch/ai-work-log/` is reserved for the agent work history.

* Create a separate Markdown file for each discrete task in `.scratch/ai-work-log/`.
* Name files `YYYY-MM-DD-HHMM_short-title.md`, using a 24-hour local time with no seconds and a short lowercase, underscore- or hyphen-separated title of 60 characters or fewer.
* Work log files are **append-only**: add new information below existing entries; never rewrite or delete prior entries.
* Record the task, investigation notes, decisions, commands, test results, and final outcome so future sessions can pick up the context.
