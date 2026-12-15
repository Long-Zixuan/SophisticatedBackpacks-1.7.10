package net.p3pp3rf1y.sophisticatedbackpacks.upgrades.refill;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.p3pp3rf1y.sophisticatedbackpacks.api.ITickableUpgrade;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.upgrades.FilteredUpgradeWrapperBase;
import net.p3pp3rf1y.sophisticatedbackpacks.upgrades.UpgradeType;

/** Keeps the player's held stack topped up with matching filtered items from the backpack. */
public class RefillUpgradeWrapper extends FilteredUpgradeWrapperBase implements ITickableUpgrade {
	private int cooldown;

	public RefillUpgradeWrapper(BackpackWrapper backpackWrapper, int upgradeSlot, UpgradeType type, int filterSlotCount) {
		super(backpackWrapper, upgradeSlot, type, filterSlotCount);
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

		ItemStack held = player.getCurrentEquippedItem();
		if (held == null || held.stackSize >= held.getMaxStackSize() || !getFilterLogic().matchesFilter(held)) {
			return;
		}

		BackpackWrapper wrapper = getBackpackWrapper();
		for (int i = 0; i < wrapper.getSizeInventory(); i++) {
			ItemStack stack = wrapper.getStackInSlot(i);
			if (stack != null && stack.isItemEqual(held) && ItemStack.areItemStackTagsEqual(stack, held)) {
				int move = Math.min(held.getMaxStackSize() - held.stackSize, stack.stackSize);
				if (move > 0) {
					held.stackSize += move;
					stack.stackSize -= move;
					wrapper.setInventorySlotContents(i, stack.stackSize <= 0 ? null : stack);
				}
				return;
			}
		}
	}
}
