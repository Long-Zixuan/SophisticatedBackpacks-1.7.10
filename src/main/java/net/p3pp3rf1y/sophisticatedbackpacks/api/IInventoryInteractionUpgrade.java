package net.p3pp3rf1y.sophisticatedbackpacks.api;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;

/** Upgrades that interact with a target inventory on sneak-right-click (restock, deposit). */
public interface IInventoryInteractionUpgrade {
	/** @return true if anything was moved */
	boolean onInventoryInteract(EntityPlayer player, IInventory target);
}
