package net.p3pp3rf1y.sophisticatedbackpacks.util;

import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.p3pp3rf1y.sophisticatedbackpacks.SophisticatedBackpacks;

/**
 * Central helper for registering mod content and looking up optional (soft-dependency) content.
 */
public final class RegistryHelper {
	private RegistryHelper() {}

	public static final String MOD_ID = SophisticatedBackpacks.MOD_ID;

	/** Registers an item with the standard unlocalized name, texture name and creative tab. */
	public static <T extends Item> T registerItem(T item, String name) {
		item.setUnlocalizedName(MOD_ID + "." + name);
		item.setTextureName(MOD_ID + ":" + name);
		item.setCreativeTab(SophisticatedBackpacks.tab);
		GameRegistry.registerItem(item, name);
		return item;
	}

	/** Registers a music disc (unlocalized name "record" so it shows up as "Music Disc" like vanilla records). */
	public static <T extends Item> T registerRecord(T item, String name, String textureName) {
		item.setUnlocalizedName("record");
		item.setTextureName(MOD_ID + ":" + textureName);
		item.setCreativeTab(SophisticatedBackpacks.tab);
		GameRegistry.registerItem(item, name);
		return item;
	}

	/** Registers a block without an ItemBlock (the item form is a separate BackpackItem under the same name). */
	public static <T extends Block> T registerBlock(T block, String name) {
		block.setBlockName(MOD_ID + "." + name);
		block.setBlockTextureName(MOD_ID + ":" + name);
		block.setCreativeTab(SophisticatedBackpacks.tab);
		// null itemclass => block only, no auto-generated ItemBlock, otherwise its name collides
		// with the matching BackpackItem registered in ModItems.
		GameRegistry.registerBlock(block, null, name);
		return block;
	}

	/** Registers a block with a custom ItemBlock class. */
	public static <T extends Block> T registerBlock(T block, Class<? extends net.minecraft.item.ItemBlock> itemBlockClass, String name) {
		block.setBlockName(MOD_ID + "." + name);
		block.setBlockTextureName(MOD_ID + ":" + name);
		block.setCreativeTab(SophisticatedBackpacks.tab);
		GameRegistry.registerBlock(block, itemBlockClass, name);
		return block;
	}

	public static Item findItem(String modId, String name) {
		return GameRegistry.findItem(modId, name);
	}

	public static Block findBlock(String modId, String name) {
		return GameRegistry.findBlock(modId, name);
	}
}
