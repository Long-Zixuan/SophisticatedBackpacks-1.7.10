package net.p3pp3rf1y.sophisticatedbackpacks.upgrades;

import net.minecraft.item.ItemStack;
import net.p3pp3rf1y.sophisticatedbackpacks.util.ItemBase;

/**
 * Base class for every backpack upgrade item. Upgrades are single-slot items that carry an
 * {@link UpgradeType} used to dispatch behavior inside a backpack.
 */
public class UpgradeItemBase extends ItemBase {
	private final UpgradeType type;

	public UpgradeItemBase(UpgradeType type) {
		this.type = type;
		setMaxStackSize(1);
	}

	public UpgradeType getUpgradeType() {
		return type;
	}

	/** Convenience: an empty ItemStack of this upgrade. */
	public ItemStack asStack() {
		return new ItemStack(this);
	}
}
