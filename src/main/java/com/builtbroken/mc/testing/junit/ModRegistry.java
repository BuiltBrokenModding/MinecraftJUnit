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
 * In-between registry for anything that a mod normally needs to register with
 * MC or Forge. This should only be used for JUnit tests and never for an actual
 * mod.
 *
 * <p>
 * Registration writes directly to the vanilla {@link Registry} objects, so
 * registering the same name twice in one JVM fails. Names are not modified by
 * this class; see {@link #registerBlock(Block, String)}.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class ModRegistry
{
	/**
	 * Registers a block and a default {@link BlockItem} for it under the given
	 * name.
	 *
	 * @param block
	 *            The block to register
	 * @param name
	 *            The full registry name, in the form {@code modid:name}. The name
	 *            is passed to {@link ResourceLocation#ResourceLocation(String)}
	 *            as-is and is <strong>not</strong> prefixed with a mod id; a name
	 *            without a namespace is registered in the {@code minecraft}
	 *            namespace.
	 * @param <B>
	 *            The block type.
	 * @return the registered block
	 * @throws IllegalArgumentException
	 *             if a block or item is already registered under the name, or the
	 *             item cannot be constructed
	 */
	public static <B extends Block> B registerBlock(B block, String name)
	{
		return registerBlock(block, BlockItem.class, name);
	}

	/**
	 * Registers a block, optionally with an associated item, under the given name.
	 *
	 * @param block
	 *            The block to register
	 * @param itemclass
	 *            The item type to register with it; it must declare a public
	 *            {@code (Block, Item.Properties)} constructor. {@code null}
	 *            registers a block without an associated item.
	 * @param name
	 *            The full registry name, in the form {@code modid:name}. The name
	 *            is passed to {@link ResourceLocation#ResourceLocation(String)}
	 *            as-is and is <strong>not</strong> prefixed with a mod id; a name
	 *            without a namespace is registered in the {@code minecraft}
	 *            namespace.
	 * @param <B>
	 *            The block type.
	 * @return the registered block
	 * @throws IllegalArgumentException
	 *             if a block or item is already registered under the name, or the
	 *             item cannot be constructed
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
