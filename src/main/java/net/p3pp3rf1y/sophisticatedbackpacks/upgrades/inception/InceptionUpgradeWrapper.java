package net.p3pp3rf1y.sophisticatedbackpacks.upgrades.inception;

import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.upgrades.UpgradeType;
import net.p3pp3rf1y.sophisticatedbackpacks.upgrades.UpgradeWrapperBase;

/**
 * Inception upgrade: allows backpacks to be placed inside this backpack. No tick behavior; it is
 * detected via {@code hasUpgrade(INCEPTION)} when validating item placement / pickup.
 */
public class InceptionUpgradeWrapper extends UpgradeWrapperBase {
	public InceptionUpgradeWrapper(BackpackWrapper backpackWrapper, int upgradeSlot, UpgradeType type) {
		super(backpackWrapper, upgradeSlot, type);
	}
}
