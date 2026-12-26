package com.builtbroken.mc.testing.junit.helpers;

import lombok.AccessLevel;
import lombok.Getter;

/** The standard dimensions for the two vanilla crafting grids. */
@Getter(AccessLevel.PACKAGE)
public enum CraftingGridType
{
	/** The 3x3 grid of a crafting table. */
	CRAFTING_TABLE(3, 3),
	/** The 2x2 grid in the player's inventory screen. */
	PLAYER_INVENTORY(2, 2);

	private final int defaultWidth;
	private final int defaultHeight;

	CraftingGridType(int defaultWidth, int defaultHeight)
	{
		this.defaultWidth = defaultWidth;
		this.defaultHeight = defaultHeight;
	}
}
