# Testing inventory screens without launching the client

`InventoryScreenTestHelper` provides reusable slot-coordinate assertions, a schematic renderer, and pixel assertions for inventory-style containers. It lives in this repository's test source set and is an example utility, not part of the published main library artifact. Use it here to check container layout and simple schematic pixel behavior when an initialized Minecraft client renderer is not available.

[`TestFurnaceUi`](../../src/test/java/com/builtbroken/tests/example/TestFurnaceUi.java) demonstrates furnace, dispenser, three-row chest, and smoker layouts. It also checks furnace item insertion rules and an item-name tooltip in an in-memory Java2D pixel buffer. Run that focused example with:

```powershell
.\gradlew.bat test --tests com.builtbroken.tests.example.TestFurnaceUi
```

## Limitations

The pixel buffer is only a simulation built from the container's slot data and the stack's display name. It does not render `FurnaceScreen`, `DispenserScreen`, `ChestScreen`, or `SmokerScreen`; load their textures; run Minecraft's item or font tooltip rendering; or exercise OpenGL. Validating actual client visuals requires an initialized client rendering context. Repository agents can optionally use Minecraft Mod MCP to compare mocked behavior with the corresponding behavior in a real client; see [`AGENTS.md`](../../AGENTS.md) for local setup guidance.

## Examples and helper source

- Test-only helper source: [`InventoryScreenTestHelper`](../../src/test/java/com/builtbroken/mc/testing/junit/helpers/InventoryScreenTestHelper.java)
- Layout and schematic-pixel examples: [`TestFurnaceUi`](../../src/test/java/com/builtbroken/tests/example/TestFurnaceUi.java)