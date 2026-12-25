# Brewing stand

`PotionHelper` checks a brewing conversion by comparing the expected potion with the result of combining an input potion and ingredient.

```java
PotionHelper.assertBrews(expectedPotion, inputPotion, ingredient);
```

- Helper source: [`PotionHelper`](../../../src/main/java/com/builtbroken/mc/testing/junit/helpers/PotionHelper.java)
- Example test: [`TestPotionHelper`](../../../src/test/java/com/builtbroken/tests/example/TestPotionHelper.java)