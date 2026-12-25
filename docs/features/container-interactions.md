# Testing container interactions

Use `ContainerTestHelper` to check a container's slot contents and transfer behavior without automating a rendered client screen. It can copy a stack into a slot, assert a slot's contents, run a caller-supplied tick action repeatedly before checking a slot, and simulate shift-click through the container's quick-move path.

## Example

```java
ContainerTestHelper.setSlot(container, 0, inputStack);
ContainerTestHelper.assertSlotAfterTicks(container, 0, expectedStack, 20, () -> tile.tick());
ContainerTestHelper.shiftClick(container, player, 0);
ContainerTestHelper.assertSlot(container, 0, ItemStack.EMPTY);
ContainerTestHelper.assertSlot(container, destinationSlot, expectedStack);
```

Slot indices and expected transfer destinations are specific to the container under test. After a shift-click, assert both the affected source and destination slots; the helper invokes the container's quick-move behavior but does not automate rendered client screens.

## Examples and API

- API source: [`ContainerTestHelper`](../../src/main/java/com/builtbroken/mc/testing/junit/helpers/ContainerTestHelper.java)
- Slot setup, repeated tick assertions, and shift-click: [`TestContainerTestHelper`](../../src/test/java/com/builtbroken/mc/testing/junit/helpers/TestContainerTestHelper.java)