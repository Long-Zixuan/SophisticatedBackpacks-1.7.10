package net.p3pp3rf1y.sophisticatedbackpacks.upgrades.stack;

import net.minecraft.item.ItemStack;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.upgrades.StackUpgradeItem;
import net.p3pp3rf1y.sophisticatedbackpacks.upgrades.UpgradeType;
import net.p3pp3rf1y.sophisticatedbackpacks.upgrades.UpgradeWrapperBase;

public class StackUpgradeWrapper extends UpgradeWrapperBase {
	public StackUpgradeWrapper(BackpackWrapper backpackWrapper, int upgradeSlot, UpgradeType type) {
		super(backpackWrapper, upgradeSlot, type);
	}

	public int getStackSizeMultiplier() {
		ItemStack stack = getBackpackWrapper().getUpgradeInventory().getStackInSlot(getUpgradeSlot());
		if (stack != null && stack.getItem() instanceof StackUpgradeItem) {
			return ((StackUpgradeItem) stack.getItem()).getStackSizeMultiplier();
		}
		return 1;
	}
}
