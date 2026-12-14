package net.p3pp3rf1y.sophisticatedbackpacks.util;

import net.minecraft.item.Item;
import net.p3pp3rf1y.sophisticatedbackpacks.SophisticatedBackpacks;

/**
 * Base item class: registers the mod creative tab by default.
 */
public class ItemBase extends Item {
	public ItemBase() {
		setCreativeTab(SophisticatedBackpacks.tab);
	}

	public ItemBase setStackSize(int size) {
		setMaxStackSize(size);
		return this;
	}
}
