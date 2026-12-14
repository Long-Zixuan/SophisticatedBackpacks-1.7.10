package net.p3pp3rf1y.sophisticatedbackpacks.common.gui;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.p3pp3rf1y.sophisticatedbackpacks.upgrades.cooking.CookingLogic;

/**
 * Three-slot inventory (0 = input, 1 = fuel, 2 = output) that delegates to a mutable
 * {@link CookingLogic}. The logic is swapped in/out as the open upgrade tab changes.
 */
public class CookingInventory implements IInventory {
	private CookingLogic logic;

	public void setLogic(CookingLogic logic) {
		this.logic = logic;
	}

	public CookingLogic getLogic() {
		return logic;
	}

	@Override
	public int getSizeInventory() {
		return 3;
	}

	@Override
	public ItemStack getStackInSlot(int slot) {
		if (logic == null) {
			return null;
		}
		switch (slot) {
			case 0:
				return logic.getInput();
			case 1:
				return logic.getFuel();
			default:
				return logic.getOutput();
		}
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
		if (stack.stackSize == 0) {
			setInventorySlotContents(slot, null);
		} else {
			setInventorySlotContents(slot, stack);
		}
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
		if (logic == null) {
			return;
		}
		switch (slot) {
			case 0:
				logic.setInput(stack);
				break;
			case 1:
				logic.setFuel(stack);
				break;
			default:
				logic.setOutput(stack);
				break;
		}
	}

	@Override
	public String getInventoryName() {
		return "cooking";
	}

	@Override
	public boolean hasCustomInventoryName() {
		return false;
	}

	@Override
	public int getInventoryStackLimit() {
		return 64;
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
