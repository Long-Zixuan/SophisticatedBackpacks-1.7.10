package net.p3pp3rf1y.sophisticatedbackpacks.util;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackItem;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackWrapper;

import java.util.ArrayList;
import java.util.List;

public final class InventoryHelper {
	private InventoryHelper() {}

	/** Inserts as much of {@code stack} into the backpack as fits and returns the leftover. */
	public static ItemStack insertIntoBackpack(BackpackWrapper wrapper, ItemStack stack) {
		return insertIntoInventory(wrapper, stack);
	}

	/**
	 * Inserts as much of {@code stack} into {@code inventory} as fits and returns the leftover
	 * (or {@code null} if everything fit). Respects the inventory's stack limit and item validity.
	 */
	public static ItemStack insertIntoInventory(IInventory inventory, ItemStack stack) {
		ItemStack remaining = stack.copy();
		int limit = inventory.getInventoryStackLimit();

		for (int i = 0; i < inventory.getSizeInventory() && remaining.stackSize > 0; i++) {
			ItemStack slotStack = inventory.getStackInSlot(i);
			if (slotStack != null && inventory.isItemValidForSlot(i, remaining)
					&& slotStack.isItemEqual(remaining) && ItemStack.areItemStackTagsEqual(slotStack, remaining)) {
				int max = Math.min(limit, slotStack.getMaxStackSize());
				int move = Math.min(remaining.stackSize, max - slotStack.stackSize);
				if (move > 0) {
					slotStack.stackSize += move;
					remaining.stackSize -= move;
					inventory.setInventorySlotContents(i, slotStack);
				}
			}
		}

		for (int i = 0; i < inventory.getSizeInventory() && remaining.stackSize > 0; i++) {
			if (inventory.getStackInSlot(i) == null && inventory.isItemValidForSlot(i, remaining)) {
				int move = Math.min(remaining.stackSize, Math.min(limit, remaining.getMaxStackSize()));
				ItemStack toPut = remaining.copy();
				toPut.stackSize = move;
				inventory.setInventorySlotContents(i, toPut);
				remaining.stackSize -= move;
			}
		}

		return remaining.stackSize <= 0 ? null : remaining;
	}

	/** Returns wrappers for every backpack worn in the player's armor slots. */
	public static List<BackpackWrapper> getWornBackpacks(EntityPlayer player) {
		List<BackpackWrapper> backpacks = new ArrayList<BackpackWrapper>();
		for (int i = 0; i < 4; i++) {
			ItemStack armor = player.getCurrentArmor(i);
			if (armor != null && armor.getItem() instanceof BackpackItem) {
				backpacks.add(new BackpackWrapper(armor));
			}
		}
		return backpacks;
	}
}
