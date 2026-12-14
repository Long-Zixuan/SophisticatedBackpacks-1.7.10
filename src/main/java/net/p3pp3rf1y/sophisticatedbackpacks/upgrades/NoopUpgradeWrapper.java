package net.p3pp3rf1y.sophisticatedbackpacks.upgrades;

import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.upgrades.UpgradeType;

/** Placeholder wrapper for upgrades whose behavior is not yet implemented. */
public class NoopUpgradeWrapper extends UpgradeWrapperBase {
	public NoopUpgradeWrapper(BackpackWrapper backpackWrapper, int upgradeSlot, UpgradeType type) {
		super(backpackWrapper, upgradeSlot, type);
	}
}
