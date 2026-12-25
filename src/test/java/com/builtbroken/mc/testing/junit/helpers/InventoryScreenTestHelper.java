package com.builtbroken.mc.testing.junit.helpers;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.Objects;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.minecraft.inventory.container.Container;
import net.minecraft.inventory.container.Slot;
import org.junit.jupiter.api.Assertions;

/**
 * Utilities for testing inventory-screen layouts with a software-rendered
 * schematic.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class InventoryScreenTestHelper
{
	public static final Color PANEL_COLOR = new Color(90, 64, 42);
	public static final Color SLOT_COLOR = new Color(48, 48, 48);
	public static final Color ITEM_COLOR = new Color(220, 180, 40);
	public static final Color TOOLTIP_COLOR = new Color(24, 24, 24);
	public static final Color TOOLTIP_TEXT_COLOR = Color.WHITE;

	/**
	 * Asserts the GUI-relative location of a container slot.
	 *
	 * @param container
	 *            the container whose slot should be checked
	 * @param slotIndex
	 *            the slot index to check
	 * @param expectedX
	 *            the expected GUI-relative X coordinate
	 * @param expectedY
	 *            the expected GUI-relative Y coordinate
	 */
	public static void assertSlotLocation(Container container, int slotIndex, int expectedX, int expectedY)
	{
		Objects.requireNonNull(container, "container");
		Slot slot = container.getSlot(slotIndex);
		Assertions.assertEquals(expectedX, slot.xPos, "x position of container slot " + slotIndex);
		Assertions.assertEquals(expectedY, slot.yPos, "y position of container slot " + slotIndex);
	}

	/**
	 * Draws a schematic of a container into a pixel buffer. This uses slot
	 * positions and stack display names only; it does not invoke Minecraft's client
	 * renderer.
	 *
	 * @param container
	 *            the container providing slots and item stacks
	 * @param screenWidth
	 *            the width of the whole pixel buffer
	 * @param screenHeight
	 *            the height of the whole pixel buffer
	 * @param panelWidth
	 *            the inventory panel width
	 * @param panelHeight
	 *            the inventory panel height
	 * @param hoveredSlot
	 *            the slot whose stack name should be drawn as a tooltip, or -1 for
	 *            no tooltip
	 * @return the rendered schematic pixel buffer
	 */
	public static BufferedImage renderSchematic(Container container, int screenWidth, int screenHeight, int panelWidth,
			int panelHeight, int hoveredSlot)
	{
		Objects.requireNonNull(container, "container");
		if (screenWidth < 1 || screenHeight < 1 || panelWidth < 1 || panelHeight < 1)
		{
			throw new IllegalArgumentException("Screen and panel dimensions must be positive.");
		}
		if (hoveredSlot < -1)
		{
			throw new IllegalArgumentException("Hovered slot must be -1 or a valid container slot: " + hoveredSlot);
		}

		int guiLeft = (screenWidth - panelWidth) / 2;
		int guiTop = (screenHeight - panelHeight) / 2;
		BufferedImage image = new BufferedImage(screenWidth, screenHeight, BufferedImage.TYPE_INT_ARGB);
		Graphics2D graphics = image.createGraphics();
		try
		{
			graphics.setColor(PANEL_COLOR);
			graphics.fillRect(guiLeft, guiTop, panelWidth, panelHeight);
			for (int slotIndex = 0; slotIndex < container.inventorySlots.size(); slotIndex++)
			{
				Slot slot = container.getSlot(slotIndex);
				int x = guiLeft + slot.xPos;
				int y = guiTop + slot.yPos;
				graphics.setColor(SLOT_COLOR);
				graphics.fillRect(x, y, 16, 16);
				if (slot.getHasStack())
				{
					graphics.setColor(ITEM_COLOR);
					graphics.fillRect(x + 4, y + 4, 8, 8);
				}
			}

			if (hoveredSlot >= 0)
			{
				Slot slot = container.getSlot(hoveredSlot);
				if (slot.getHasStack())
				{
					String tooltipText = slot.getStack().getDisplayName().getString();
					int tooltipX = guiLeft + slot.xPos + 20;
					int tooltipY = guiTop + slot.yPos;
					graphics.setColor(TOOLTIP_COLOR);
					graphics.fillRect(tooltipX, tooltipY, 104, 26);
					graphics.setColor(TOOLTIP_TEXT_COLOR);
					graphics.drawString(tooltipText, tooltipX + 4, tooltipY + 17);
				}
			}
		} finally
		{
			graphics.dispose();
		}
		return image;
	}

	/**
	 * Asserts the color of a single pixel.
	 *
	 * @param image
	 *            the pixel buffer to inspect
	 * @param x
	 *            the pixel's X coordinate
	 * @param y
	 *            the pixel's Y coordinate
	 * @param expectedColor
	 *            the expected pixel color
	 * @param message
	 *            the assertion message
	 */
	public static void assertPixel(BufferedImage image, int x, int y, Color expectedColor, String message)
	{
		Objects.requireNonNull(image, "image");
		Objects.requireNonNull(expectedColor, "expectedColor");
		Assertions.assertEquals(expectedColor.getRGB(), image.getRGB(x, y), message);
	}

	/**
	 * Asserts that a region contains at least one pixel of the requested color.
	 *
	 * @param image
	 *            the pixel buffer to inspect
	 * @param x
	 *            the region's left coordinate
	 * @param y
	 *            the region's top coordinate
	 * @param width
	 *            the region width
	 * @param height
	 *            the region height
	 * @param expectedColor
	 *            the pixel color to find
	 * @param message
	 *            the assertion message
	 */
	public static void assertHasPixel(BufferedImage image, int x, int y, int width, int height, Color expectedColor,
			String message)
	{
		Objects.requireNonNull(image, "image");
		Objects.requireNonNull(expectedColor, "expectedColor");
		for (int pixelY = y; pixelY < y + height; pixelY++)
		{
			for (int pixelX = x; pixelX < x + width; pixelX++)
			{
				if (image.getRGB(pixelX, pixelY) == expectedColor.getRGB())
				{
					return;
				}
			}
		}
		Assertions.fail(message);
	}
}
