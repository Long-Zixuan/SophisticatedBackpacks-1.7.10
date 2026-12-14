package net.p3pp3rf1y.sophisticatedbackpacks.upgrades.pickup;

import net.minecraft.item.ItemStack;
import net.p3pp3rf1y.sophisticatedbackpacks.api.IPickupResponseUpgrade;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackItem;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.upgrades.FilteredUpgradeWrapperBase;
import net.p3pp3rf1y.sophisticatedbackpacks.upgrades.UpgradeType;

public class PickupUpgradeWrapper extends FilteredUpgradeWrapperBase implements IPickupResponseUpgrade {
	public PickupUpgradeWrapper(BackpackWrapper backpackWrapper, int upgradeSlot, UpgradeType type, int filterSlotCount) {
		super(backpackWrapper, upgradeSlot, type, filterSlotCount);
	}

	@Override
	public boolean shouldPickupItem(ItemStack stack) {
		// Backpacks are only auto-picked-up when the Inception upgrade is present.
		if (stack.getItem() instanceof BackpackItem) {
			return getBackpackWrapper().getUpgradeHandler().hasUpgrade(UpgradeType.INCEPTION)
					&& getFilterLogic().matchesFilter(stack);
		}
		return getFilterLogic().matchesFilter(stack);
	}
}
