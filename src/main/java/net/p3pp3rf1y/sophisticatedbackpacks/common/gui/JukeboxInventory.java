package net.p3pp3rf1y.sophisticatedbackpacks.common.gui;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.p3pp3rf1y.sophisticatedbackpacks.upgrades.jukebox.JukeboxUpgradeWrapper;

/** Single-slot inventory (0 = music disc) that delegates to a mutable jukebox wrapper. */
public class JukeboxInventory implements IInventory {
	private JukeboxUpgradeWrapper jukebox;

	public void setJukebox(JukeboxUpgradeWrapper jukebox) {
		this.jukebox = jukebox;
	}

	public JukeboxUpgradeWrapper getJukebox() {
		return jukebox;
	}

	@Override
	public int getSizeInventory() {
		return 1;
	}

	@Override
	public ItemStack getStackInSlot(int slot) {
		return jukebox == null ? null : jukebox.getDisc();
	}

	@Override
	public ItemStack decrStackSize(int slot, int amount) {
		ItemStack stack = getStackInSlot(slot);
		if (stack == null) {
			return null;
		}
		setInventorySlotContents(slot, null);
		return stack;
	}

	@Override
	public ItemStack getStackInSlotOnClosing(int slot) {
		ItemStack stack = getStackInSlot(slot);
		setInventorySlotContents(slot, null);
		return stack;
	}

	@Override
	public void setInventorySlotContents(int slot, ItemStack stack) {
		if (jukebox != null) {
			jukebox.setDisc(stack);
		}
	}

	@Override
	public String getInventoryName() {
		return "jukebox";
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
		return stack.getItem() instanceof net.minecraft.item.ItemRecord;
	}
}
