package net.p3pp3rf1y.sophisticatedbackpacks.api;

/**
 * Minimal energy-storage interface mirroring the CoFH RF API shape so it can be mapped to RF later.
 */
public interface IEnergyStorage {
	int receiveEnergy(int maxReceive, boolean simulate);

	int extractEnergy(int maxExtract, boolean simulate);

	int getEnergyStored();

	int getMaxEnergyStored();
}
