package net.p3pp3rf1y.sophisticatedbackpacks.upgrades.tank;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.fluids.FluidStack;
import net.p3pp3rf1y.sophisticatedbackpacks.Config;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.upgrades.UpgradeType;
import net.p3pp3rf1y.sophisticatedbackpacks.upgrades.UpgradeWrapperBase;

/**
 * Tank upgrade: stores a single fluid in the backpack. Capacity is scaled by the backpack's slot
 * rows and the stack multiplier.
 */
public class TankUpgradeWrapper extends UpgradeWrapperBase {
	public TankUpgradeWrapper(BackpackWrapper backpackWrapper, int upgradeSlot, UpgradeType type) {
		super(backpackWrapper, upgradeSlot, type);
	}

	public FluidStack getFluid() {
		NBTTagCompound nbt = getNbt();
		if (!nbt.hasKey("fluid")) {
			return null;
		}
		return FluidStack.loadFluidStackFromNBT(nbt.getCompoundTag("fluid"));
	}

	public void setFluid(FluidStack fluid) {
		NBTTagCompound nbt = getNbt();
		if (fluid == null) {
			nbt.removeTag("fluid");
		} else {
			nbt.setTag("fluid", fluid.writeToNBT(new NBTTagCompound()));
		}
	}

	public int getCapacity() {
		BackpackWrapper wrapper = getBackpackWrapper();
		int columns = wrapper.getSizeInventory() > 81 ? 12 : 9;
		int rows = Math.max(1, (int) Math.ceil((double) wrapper.getSizeInventory() / columns));
		return Config.COMMON.tankUpgrade.capacityPerSlotRow * rows * wrapper.getStackMultiplier();
	}

	public int fill(FluidStack resource, boolean doFill) {
		if (resource == null) {
			return 0;
		}
		FluidStack current = getFluid();
		if (current == null) {
			int amount = Math.min(resource.amount, getCapacity());
			if (doFill && amount > 0) {
				setFluid(new FluidStack(resource, amount));
			}
			return amount;
		}
		if (!current.isFluidEqual(resource)) {
			return 0;
		}
		int amount = Math.min(resource.amount, getCapacity() - current.amount);
		if (doFill && amount > 0) {
			current.amount += amount;
			setFluid(current);
		}
		return amount;
	}

	public FluidStack drain(int maxDrain, boolean doDrain) {
		FluidStack current = getFluid();
		if (current == null) {
			return null;
		}
		int amount = Math.min(current.amount, maxDrain);
		FluidStack result = new FluidStack(current, amount);
		if (doDrain && amount > 0) {
			current.amount -= amount;
			setFluid(current.amount <= 0 ? null : current);
		}
		return result;
	}
}
