package net.p3pp3rf1y.sophisticatedbackpacks.upgrades;

import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.upgrades.filter.FilterLogic;

/**
 * Base class for upgrades that carry an item filter (pickup, magnet, feeding, void, ...).
 */
public abstract class FilteredUpgradeWrapperBase extends UpgradeWrapperBase {
	private final FilterLogic filterLogic;

	protected FilteredUpgradeWrapperBase(BackpackWrapper backpackWrapper, int upgradeSlot, UpgradeType type, int filterSlotCount) {
		super(backpackWrapper, upgradeSlot, type);
		this.filterLogic = new FilterLogic(backpackWrapper, upgradeSlot, filterSlotCount);
	}

	public FilterLogic getFilterLogic() {
		return filterLogic;
	}
}
