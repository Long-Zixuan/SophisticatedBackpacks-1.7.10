package net.p3pp3rf1y.sophisticatedbackpacks.upgrades.battery;

import net.p3pp3rf1y.sophisticatedbackpacks.Config;
import net.p3pp3rf1y.sophisticatedbackpacks.api.IEnergyStorage;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.upgrades.UpgradeType;
import net.p3pp3rf1y.sophisticatedbackpacks.upgrades.UpgradeWrapperBase;

/**
 * Battery upgrade: stores energy in the backpack. Capacity is scaled by the backpack's slot rows
 * and the stack multiplier.
 */
public class BatteryUpgradeWrapper extends UpgradeWrapperBase implements IEnergyStorage {
	public BatteryUpgradeWrapper(BackpackWrapper backpackWrapper, int upgradeSlot, UpgradeType type) {
		super(backpackWrapper, upgradeSlot, type);
	}

	@Override
	public int getEnergyStored() {
		return getNbt().getInteger("energy");
	}

	public void setEnergyStored(int energy) {
		getNbt().setInteger("energy", Math.max(0, energy));
	}

	@Override
	public int getMaxEnergyStored() {
		BackpackWrapper wrapper = getBackpackWrapper();
		int columns = wrapper.getSizeInventory() > 81 ? 12 : 9;
		int rows = Math.max(1, (int) Math.ceil((double) wrapper.getSizeInventory() / columns));
		return Config.COMMON.batteryUpgrade.energyPerSlotRow * rows * wrapper.getStackMultiplier();
	}

	@Override
	public int receiveEnergy(int maxReceive, boolean simulate) {
		int stored = getEnergyStored();
		int receive = Math.min(maxReceive, getMaxEnergyStored() - stored);
		if (!simulate && receive > 0) {
			setEnergyStored(stored + receive);
		}
		return receive;
	}

	@Override
	public int extractEnergy(int maxExtract, boolean simulate) {
		int stored = getEnergyStored();
		int extract = Math.min(maxExtract, stored);
		if (!simulate && extract > 0) {
			setEnergyStored(stored - extract);
		}
		return extract;
	}
}
