package net.p3pp3rf1y.sophisticatedbackpacks.api;

import net.minecraft.item.ItemStack;

/** Upgrades that react to item pickup and can claim items into the backpack. */
public interface IPickupResponseUpgrade {
	boolean shouldPickupItem(ItemStack stack);
}
