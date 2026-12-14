package net.p3pp3rf1y.sophisticatedbackpacks.common.gui;

import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackItem;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.upgrades.UpgradeType;

/** Main backpack inventory slot; blocks nesting backpacks unless the Inception upgrade is present. */
public class BackpackInventorySlot extends Slot {
	private final BackpackWrapper wrapper;

	public BackpackInventorySlot(BackpackWrapper wrapper, int index, int x, int y) {
		super(wrapper, index, x, y);
		this.wrapper = wrapper;
	}

	@Override
	public boolean isItemValid(ItemStack stack) {
		if (stack.getItem() instanceof BackpackItem) {
			return wrapper.getUpgradeHandler().hasUpgrade(UpgradeType.INCEPTION);
		}
		return true;
	}
}
