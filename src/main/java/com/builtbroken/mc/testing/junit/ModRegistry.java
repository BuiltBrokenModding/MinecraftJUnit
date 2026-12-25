package com.builtbroken.mc.testing.junit;

import java.lang.reflect.Constructor;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.minecraft.block.Block;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.registry.Registry;

/**
 * In-Between registry for anything that a mod normally needs to register with
 * MC or Forge. This should only be used for JUnit tests and never for actual
 * mod. Created by robert on 11/23/2014.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class ModRegistry
{
	/**
	 * Register a block with the specified mod specific name
	 *
	 * @param block
	 *            The block to register
	 * @param name
	 *            The mod-unique name to register it as, will get prefixed by your
	 *            modid.
	 * @param <B>
	 *            The block type.
	 * @return the registered block
	 */
	public static <B extends Block> B registerBlock(B block, String name)
	{
		return registerBlock(block, BlockItem.class, name);
	}

	/**
	 * Register a block with the world, with the specified item class and block name
	 *
	 * @param block
	 *            The block to register
	 * @param itemclass
	 *            The item type to register with it : null registers a block without
	 *            associated item.
	 * @param name
	 *            The mod-unique name to register it as, will get prefixed by your
	 *            modid.
	 * @param <B>
	 *            The block type.
	 * @return the registered block
	 */
	public static <B extends Block> B registerBlock(B block, Class<? extends BlockItem> itemclass, String name)
	{
		ResourceLocation location = new ResourceLocation(name);
		if (Registry.BLOCK.containsKey(location))
		{
			throw new IllegalArgumentException("Block is already registered to " + name);
		}
		if (itemclass != null && Registry.ITEM.containsKey(location))
		{
			throw new IllegalArgumentException("Item is already registered to " + name);
		}

		if (itemclass != null)
		{
			BlockItem itemBlock = createBlockItem(block, itemclass, name);
			Registry.register(Registry.BLOCK, location, block);
			Registry.register(Registry.ITEM, location, itemBlock);
		} else
		{
			Registry.register(Registry.BLOCK, location, block);
		}

		return (B) Registry.BLOCK.getOrDefault(location);
	}

	private static BlockItem createBlockItem(Block block, Class<? extends BlockItem> itemclass, String name)
	{
		try
		{
			Constructor<? extends BlockItem> constructor = itemclass.getConstructor(Block.class, Item.Properties.class);
			return constructor.newInstance(block, new Item.Properties());
		} catch (ReflectiveOperationException e)
		{
			throw new IllegalArgumentException("Could not construct block item " + itemclass.getName() + " for " + name,
					e);
		}
	}
}
