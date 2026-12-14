package net.p3pp3rf1y.sophisticatedbackpacks.common.gui;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.p3pp3rf1y.sophisticatedbackpacks.upgrades.filter.FilterLogic;

/**
 * Fixed-size (16) inventory that delegates to a mutable {@link FilterLogic}. Only the slots up to the
 * current upgrade's filter count are used; the rest stay hidden in the GUI.
 */
public class FilterInventory implements IInventory {
	public static final int MAX_FILTER_SLOTS = 16;

	private FilterLogic logic;

	public void setLogic(FilterLogic logic) {
		this.logic = logic;
	}

	public FilterLogic getLogic() {
		return logic;
	}

	@Override
	public int getSizeInventory() {
		return MAX_FILTER_SLOTS;
	}

	@Override
	public ItemStack getStackInSlot(int slot) {
		return logic == null ? null : logic.getFilterStack(slot);
	}

	@Override
	public ItemStack decrStackSize(int slot, int amount) {
		ItemStack stack = getStackInSlot(slot);
		if (stack == null) {
			return null;
		}
		if (stack.stackSize <= amount) {
			setInventorySlotContents(slot, null);
			return stack;
		}
		ItemStack result = stack.splitStack(amount);
		setInventorySlotContents(slot, stack.stackSize == 0 ? null : stack);
		markDirty();
		return result;
	}

	@Override
	public ItemStack getStackInSlotOnClosing(int slot) {
		ItemStack stack = getStackInSlot(slot);
		setInventorySlotContents(slot, null);
		return stack;
	}

	@Override
	public void setInventorySlotContents(int slot, ItemStack stack) {
		if (logic != null) {
			logic.setFilterStack(slot, stack);
		}
	}

	@Override
	public String getInventoryName() {
		return "filter";
	}

	@Override
	public boolean hasCustomInventoryName() {
		return false;
	}

	@Override
	public int getInventoryStackLimit() {
		return 1;
	}

	@Override
	public void markDirty() {
	}

	@Override
	public boolean isUseableByPlayer(EntityPlayer player) {
		return true;
	}

	@Override
	public void openInventory() {
	}

	@Override
	public void closeInventory() {
	}

	@Override
	public boolean isItemValidForSlot(int slot, ItemStack stack) {
		return true;
	}
}
