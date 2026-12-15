package net.p3pp3rf1y.sophisticatedbackpacks.upgrades.xppump;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import net.minecraftforge.fluids.FluidStack;
import net.p3pp3rf1y.sophisticatedbackpacks.api.ITickableUpgrade;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.init.ModFluids;
import net.p3pp3rf1y.sophisticatedbackpacks.upgrades.UpgradeType;
import net.p3pp3rf1y.sophisticatedbackpacks.upgrades.UpgradeWrapperBase;
import net.p3pp3rf1y.sophisticatedbackpacks.upgrades.tank.TankUpgradeWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.util.XpHelper;

/**
 * XP pump upgrade: absorbs player experience into the tank as liquid XP, or gives stored XP back to
 * the player.
 */
public class XpPumpUpgradeWrapper extends UpgradeWrapperBase implements ITickableUpgrade {
	private int cooldown;

	public XpPumpUpgradeWrapper(BackpackWrapper backpackWrapper, int upgradeSlot, UpgradeType type) {
		super(backpackWrapper, upgradeSlot, type);
	}

	@Override
	public void tick(EntityPlayer player, World world, double x, double y, double z) {
		if (player == null) {
			return;
		}
		if (cooldown > 0) {
			cooldown--;
			return;
		}
		cooldown = 20;

		TankUpgradeWrapper tank = getTank();
		if (tank == null) {
			return;
		}
		FluidStack current = tank.getFluid();
		int tankXp = current != null && current.getFluid() == ModFluids.XP ? current.amount : 0;

		if (player.experienceTotal > 0 && tankXp < tank.getCapacity()) {
			int maxAbsorb = (tank.getCapacity() - tankXp) / XpHelper.MB_PER_XP;
			int absorb = Math.min(player.experienceTotal, maxAbsorb);
			int filled = tank.fill(new FluidStack(ModFluids.XP, absorb * XpHelper.MB_PER_XP), true);
			int absorbedXp = filled / XpHelper.MB_PER_XP;
			if (absorbedXp > 0) {
				XpHelper.removeXp(player, absorbedXp);
			}
		} else if (tankXp > 0) {
			int give = Math.min(tankXp / XpHelper.MB_PER_XP, 50);
			FluidStack drained = tank.drain(give * XpHelper.MB_PER_XP, true);
			if (drained != null && drained.amount > 0) {
				XpHelper.addXp(player, drained.amount / XpHelper.MB_PER_XP);
			}
		}
	}

	private TankUpgradeWrapper getTank() {
		for (UpgradeWrapperBase upgrade : getBackpackWrapper().getUpgradeHandler().getWrappersThatImplement(TankUpgradeWrapper.class)) {
			return (TankUpgradeWrapper) upgrade;
		}
		return null;
	}
}
