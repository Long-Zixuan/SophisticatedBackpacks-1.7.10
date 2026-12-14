package net.p3pp3rf1y.sophisticatedbackpacks.api;

import net.minecraft.item.ItemStack;

/** Upgrades that destroy (void) items instead of storing them. */
public interface IVoidUpgrade {
	boolean shouldVoidItem(ItemStack stack);
}
