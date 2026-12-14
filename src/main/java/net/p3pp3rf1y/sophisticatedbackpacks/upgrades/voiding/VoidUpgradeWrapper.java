package net.p3pp3rf1y.sophisticatedbackpacks.upgrades.voiding;

import net.minecraft.item.ItemStack;
import net.p3pp3rf1y.sophisticatedbackpacks.api.IVoidUpgrade;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.upgrades.FilteredUpgradeWrapperBase;
import net.p3pp3rf1y.sophisticatedbackpacks.upgrades.UpgradeType;

public class VoidUpgradeWrapper extends FilteredUpgradeWrapperBase implements IVoidUpgrade {
	public VoidUpgradeWrapper(BackpackWrapper backpackWrapper, int upgradeSlot, UpgradeType type, int filterSlotCount) {
		super(backpackWrapper, upgradeSlot, type, filterSlotCount);
	}

	@Override
	public boolean shouldVoidItem(ItemStack stack) {
		return getFilterLogic().matchesFilter(stack);
	}
}
