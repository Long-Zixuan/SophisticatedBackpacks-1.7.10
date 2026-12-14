package net.p3pp3rf1y.sophisticatedbackpacks.util;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.p3pp3rf1y.sophisticatedbackpacks.api.IInventoryInteractionUpgrade;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.upgrades.UpgradeWrapperBase;

/**
 * Dispatches sneak-right-click inventory interaction to worn backpacks' restock / deposit upgrades.
 */
public final class InventoryInteractionHelper {
	private InventoryInteractionHelper() {}

	public static boolean tryInventoryInteraction(EntityPlayer player, World world, int x, int y, int z) {
		TileEntity tile = world.getTileEntity(x, y, z);
		if (!(tile instanceof IInventory)) {
			return false;
		}
		IInventory target = (IInventory) tile;
		boolean interacted = false;
		for (BackpackWrapper wrapper : InventoryHelper.getWornBackpacks(player)) {
			for (UpgradeWrapperBase upgrade : wrapper.getUpgradeHandler().getWrappersThatImplement(IInventoryInteractionUpgrade.class)) {
				if (upgrade.isEnabled() && ((IInventoryInteractionUpgrade) upgrade).onInventoryInteract(player, target)) {
					interacted = true;
				}
			}
		}
		return interacted;
	}
}
