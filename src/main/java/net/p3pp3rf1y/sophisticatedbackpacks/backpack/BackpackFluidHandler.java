package net.p3pp3rf1y.sophisticatedbackpacks.backpack;

import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidTankInfo;
import net.minecraftforge.fluids.IFluidHandler;
import net.p3pp3rf1y.sophisticatedbackpacks.upgrades.UpgradeWrapperBase;
import net.p3pp3rf1y.sophisticatedbackpacks.upgrades.tank.TankUpgradeWrapper;

/** Fluid handler exposed by the backpack item when a tank upgrade is present. */
public class BackpackFluidHandler implements IFluidHandler {
	private final BackpackWrapper wrapper;

	public BackpackFluidHandler(BackpackWrapper wrapper) {
		this.wrapper = wrapper;
	}

	private TankUpgradeWrapper getTank() {
		for (UpgradeWrapperBase upgrade : wrapper.getUpgradeHandler().getWrappersThatImplement(TankUpgradeWrapper.class)) {
			return (TankUpgradeWrapper) upgrade;
		}
		return null;
	}

	@Override
	public int fill(ForgeDirection from, FluidStack resource, boolean doFill) {
		TankUpgradeWrapper tank = getTank();
		return tank == null ? 0 : tank.fill(resource, doFill);
	}

	@Override
	public FluidStack drain(ForgeDirection from, FluidStack resource, boolean doDrain) {
		TankUpgradeWrapper tank = getTank();
		if (tank == null) {
			return null;
		}
		FluidStack current = tank.getFluid();
		if (current == null || resource == null || !current.isFluidEqual(resource)) {
			return null;
		}
		return tank.drain(resource.amount, doDrain);
	}

	@Override
	public FluidStack drain(ForgeDirection from, int maxDrain, boolean doDrain) {
		TankUpgradeWrapper tank = getTank();
		return tank == null ? null : tank.drain(maxDrain, doDrain);
	}

	@Override
	public boolean canFill(ForgeDirection from, Fluid fluid) {
		TankUpgradeWrapper tank = getTank();
		if (tank == null) {
			return false;
		}
		FluidStack current = tank.getFluid();
		return current == null || current.getFluid() == fluid;
	}

	@Override
	public boolean canDrain(ForgeDirection from, Fluid fluid) {
		TankUpgradeWrapper tank = getTank();
		if (tank == null) {
			return false;
		}
		FluidStack current = tank.getFluid();
		return current != null && current.getFluid() == fluid;
	}

	@Override
	public FluidTankInfo[] getTankInfo(ForgeDirection from) {
		TankUpgradeWrapper tank = getTank();
		if (tank == null) {
			return new FluidTankInfo[0];
		}
		return new FluidTankInfo[] {new FluidTankInfo(tank.getFluid(), tank.getCapacity())};
	}
}
