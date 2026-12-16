package net.p3pp3rf1y.sophisticatedbackpacks.upgrades;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;
import net.p3pp3rf1y.sophisticatedbackpacks.util.ItemBase;

import java.util.List;

/**
 * Base class for every backpack upgrade item. Upgrades are single-slot items that carry an
 * {@link UpgradeType} used to dispatch behavior inside a backpack.
 */
public class UpgradeItemBase extends ItemBase {
	private final UpgradeType type;

	public UpgradeItemBase(UpgradeType type) {
		this.type = type;
		setMaxStackSize(1);
	}

	public UpgradeType getUpgradeType() {
		return type;
	}

	/** Convenience: an empty ItemStack of this upgrade. */
	public ItemStack asStack() {
		return new ItemStack(this);
	}

	/** True when this upgrade has functional behavior in the 1.7.10 port. */
	public boolean isImplemented() {
		switch (type) {
			case FILTER:
			case ADVANCED_FILTER:
			case CRAFTING:
			case STONECUTTER:
				return false;
			default:
				return true;
		}
	}

	@Override
	@SuppressWarnings("unchecked")
	public void addInformation(ItemStack stack, EntityPlayer player, List tooltip, boolean advanced) {
		if (!isImplemented()) {
			tooltip.add(EnumChatFormatting.RED
					+ StatCollector.translateToLocal("item.sophisticatedbackpacks.upgrade.not_implemented"));
		}
	}
}
