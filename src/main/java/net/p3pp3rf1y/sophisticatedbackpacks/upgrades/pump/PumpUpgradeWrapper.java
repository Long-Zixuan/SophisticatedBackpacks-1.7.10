package net.p3pp3rf1y.sophisticatedbackpacks.upgrades.pump;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.fluids.FluidContainerRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.p3pp3rf1y.sophisticatedbackpacks.api.ITickableUpgrade;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.upgrades.UpgradeType;
import net.p3pp3rf1y.sophisticatedbackpacks.upgrades.UpgradeWrapperBase;
import net.p3pp3rf1y.sophisticatedbackpacks.upgrades.tank.TankUpgradeWrapper;

/**
 * Pump upgrade: transfers fluid between the backpack's tank and the fluid container held in the
 * player's hand (drains filled containers into the tank, fills empty containers from the tank).
 */
public class PumpUpgradeWrapper extends UpgradeWrapperBase implements ITickableUpgrade {
	private int cooldown;

	public PumpUpgradeWrapper(BackpackWrapper backpackWrapper, int upgradeSlot, UpgradeType type) {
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
		ItemStack held = player.getCurrentEquippedItem();
		if (held == null) {
			return;
		}

		if (FluidContainerRegistry.isFilledContainer(held)) {
			FluidStack fluid = FluidContainerRegistry.getFluidForFilledItem(held);
			if (fluid != null && tank.fill(fluid, false) > 0) {
				tank.fill(fluid, true);
				ItemStack empty = held.getItem().getContainerItem(held);
				if (empty != null) {
					player.inventory.setInventorySlotContents(player.inventory.currentItem, empty);
				}
			}
		} else if (FluidContainerRegistry.isEmptyContainer(held)) {
			FluidStack drained = tank.drain(FluidContainerRegistry.BUCKET_VOLUME, false);
			if (drained != null) {
				ItemStack filled = FluidContainerRegistry.fillFluidContainer(drained, held);
				if (filled != null) {
					tank.drain(FluidContainerRegistry.BUCKET_VOLUME, true);
					ItemStack remaining = held.copy();
					remaining.stackSize--;
					if (remaining.stackSize <= 0) {
						player.inventory.setInventorySlotContents(player.inventory.currentItem, filled);
					} else {
						player.inventory.setInventorySlotContents(player.inventory.currentItem, remaining);
						if (!player.inventory.addItemStackToInventory(filled)) {
							player.entityDropItem(filled, 0.0F);
						}
					}
				}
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
