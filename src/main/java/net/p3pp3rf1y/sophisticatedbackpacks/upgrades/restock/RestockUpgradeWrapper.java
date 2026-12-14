package net.p3pp3rf1y.sophisticatedbackpacks.upgrades.restock;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.p3pp3rf1y.sophisticatedbackpacks.api.IInventoryInteractionUpgrade;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.upgrades.FilteredUpgradeWrapperBase;
import net.p3pp3rf1y.sophisticatedbackpacks.upgrades.UpgradeType;
import net.p3pp3rf1y.sophisticatedbackpacks.util.InventoryHelper;

/** Restock upgrade: on sneak-right-click pulls filtered items from the target inventory into the backpack. */
public class RestockUpgradeWrapper extends FilteredUpgradeWrapperBase implements IInventoryInteractionUpgrade {
	public RestockUpgradeWrapper(BackpackWrapper backpackWrapper, int upgradeSlot, UpgradeType type, int filterSlotCount) {
		super(backpackWrapper, upgradeSlot, type, filterSlotCount);
	}

	@Override
	public boolean onInventoryInteract(EntityPlayer player, IInventory target) {
		boolean interacted = false;
		for (int i = 0; i < target.getSizeInventory(); i++) {
			ItemStack stack = target.getStackInSlot(i);
			if (stack != null && getFilterLogic().matchesFilter(stack)) {
				ItemStack leftover = InventoryHelper.insertIntoBackpack(getBackpackWrapper(), stack);
				if (leftover == null) {
					target.setInventorySlotContents(i, null);
					interacted = true;
				} else if (leftover.stackSize != stack.stackSize) {
					target.setInventorySlotContents(i, leftover);
					interacted = true;
				}
			}
		}
		return interacted;
	}
}
