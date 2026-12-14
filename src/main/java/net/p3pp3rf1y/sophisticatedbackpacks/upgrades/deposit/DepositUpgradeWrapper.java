package net.p3pp3rf1y.sophisticatedbackpacks.upgrades.deposit;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.p3pp3rf1y.sophisticatedbackpacks.api.IInventoryInteractionUpgrade;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.upgrades.FilteredUpgradeWrapperBase;
import net.p3pp3rf1y.sophisticatedbackpacks.upgrades.UpgradeType;
import net.p3pp3rf1y.sophisticatedbackpacks.util.InventoryHelper;

/** Deposit upgrade: on sneak-right-click pushes filtered items from the backpack into the target inventory. */
public class DepositUpgradeWrapper extends FilteredUpgradeWrapperBase implements IInventoryInteractionUpgrade {
	public DepositUpgradeWrapper(BackpackWrapper backpackWrapper, int upgradeSlot, UpgradeType type, int filterSlotCount) {
		super(backpackWrapper, upgradeSlot, type, filterSlotCount);
	}

	@Override
	public boolean onInventoryInteract(EntityPlayer player, IInventory target) {
		boolean interacted = false;
		BackpackWrapper wrapper = getBackpackWrapper();
		for (int i = 0; i < wrapper.getSizeInventory(); i++) {
			ItemStack stack = wrapper.getStackInSlot(i);
			if (stack != null && getFilterLogic().matchesFilter(stack)) {
				ItemStack leftover = InventoryHelper.insertIntoInventory(target, stack);
				if (leftover == null) {
					wrapper.setInventorySlotContents(i, null);
					interacted = true;
				} else if (leftover.stackSize != stack.stackSize) {
					wrapper.setInventorySlotContents(i, leftover);
					interacted = true;
				}
			}
		}
		return interacted;
	}
}
