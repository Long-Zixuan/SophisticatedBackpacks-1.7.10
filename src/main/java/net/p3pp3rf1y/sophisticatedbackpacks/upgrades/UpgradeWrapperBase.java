package net.p3pp3rf1y.sophisticatedbackpacks.upgrades;

import net.minecraft.nbt.NBTTagCompound;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackWrapper;

/**
 * Base class for per-upgrade-instance wrappers. State (enabled toggle and any upgrade-specific
 * settings) is stored in the backpack item's {@code upgradeSettings} NBT keyed by upgrade slot.
 */
public abstract class UpgradeWrapperBase {
	private final BackpackWrapper backpackWrapper;
	private final int upgradeSlot;
	private final UpgradeType type;

	protected UpgradeWrapperBase(BackpackWrapper backpackWrapper, int upgradeSlot, UpgradeType type) {
		this.backpackWrapper = backpackWrapper;
		this.upgradeSlot = upgradeSlot;
		this.type = type;
	}

	public UpgradeType getType() {
		return type;
	}

	public int getUpgradeSlot() {
		return upgradeSlot;
	}

	public BackpackWrapper getBackpackWrapper() {
		return backpackWrapper;
	}

	public boolean isEnabled() {
		NBTTagCompound nbt = getNbt();
		return !nbt.hasKey("enabled") || nbt.getBoolean("enabled");
	}

	public void setEnabled(boolean enabled) {
		getNbt().setBoolean("enabled", enabled);
	}

	public void toggleEnabled() {
		setEnabled(!isEnabled());
	}

	protected NBTTagCompound getNbt() {
		return backpackWrapper.getUpgradeSettingsForSlot(upgradeSlot);
	}
}
