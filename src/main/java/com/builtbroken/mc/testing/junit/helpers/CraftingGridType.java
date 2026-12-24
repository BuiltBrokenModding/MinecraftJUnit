package com.builtbroken.mc.testing.junit.helpers;

import lombok.AccessLevel;
import lombok.Getter;

/**
 * The standard dimensions for the two vanilla crafting grids.
 */
@Getter(AccessLevel.PACKAGE)
public enum CraftingGridType
{
    CRAFTING_TABLE(3, 3),
    PLAYER_INVENTORY(2, 2);

    private final int defaultWidth;
    private final int defaultHeight;

    CraftingGridType(int defaultWidth, int defaultHeight)
    {
        this.defaultWidth = defaultWidth;
        this.defaultHeight = defaultHeight;
    }
}