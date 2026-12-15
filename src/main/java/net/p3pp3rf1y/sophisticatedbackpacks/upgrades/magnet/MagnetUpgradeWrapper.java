package net.p3pp3rf1y.sophisticatedbackpacks.upgrades.magnet;

import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;
import net.p3pp3rf1y.sophisticatedbackpacks.Config;
import net.p3pp3rf1y.sophisticatedbackpacks.api.ITickableUpgrade;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.upgrades.FilteredUpgradeWrapperBase;
import net.p3pp3rf1y.sophisticatedbackpacks.upgrades.UpgradeType;

import java.util.List;

public class MagnetUpgradeWrapper extends FilteredUpgradeWrapperBase implements ITickableUpgrade {
	public MagnetUpgradeWrapper(BackpackWrapper backpackWrapper, int upgradeSlot, UpgradeType type, int filterSlotCount) {
		super(backpackWrapper, upgradeSlot, type, filterSlotCount);
	}

	@Override
	public void tick(EntityPlayer player, World world, double x, double y, double z) {
		if (player == null) {
			return;
		}
		int range = getType() == UpgradeType.ADVANCED_MAGNET
				? Config.COMMON.advancedMagnetUpgrade.magnetRange
				: Config.COMMON.magnetUpgrade.magnetRange;

		@SuppressWarnings("unchecked")
		List<EntityItem> items = world.getEntitiesWithinAABB(EntityItem.class,
				AxisAlignedBB.getBoundingBox(player.posX - range, player.posY - range, player.posZ - range,
						player.posX + range, player.posY + range, player.posZ + range));
		for (EntityItem item : items) {
			if (item.isDead || item.age < 10 || item.getEntityItem() == null || !getFilterLogic().matchesFilter(item.getEntityItem())) {
				continue;
			}
			double dx = player.posX - item.posX;
			double dy = player.posY + 0.5D - item.posY;
			double dz = player.posZ - item.posZ;
			double distSq = dx * dx + dy * dy + dz * dz;
			if (distSq < 0.5D) {
				continue;
			}
			double dist = Math.sqrt(distSq);
			double speed = 0.18D;
			item.motionX += dx / dist * speed;
			item.motionY += dy / dist * speed;
			item.motionZ += dz / dist * speed;
		}
	}
}
