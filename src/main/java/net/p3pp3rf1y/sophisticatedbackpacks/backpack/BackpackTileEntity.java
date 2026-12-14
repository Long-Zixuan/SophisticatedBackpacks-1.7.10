package net.p3pp3rf1y.sophisticatedbackpacks.backpack;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;

public class BackpackTileEntity extends TileEntity {
	private ItemStack backpack;

	public void setBackpack(ItemStack stack) {
		backpack = stack == null ? null : stack.copy();
		markDirty();
	}

	public ItemStack getBackpack() {
		return backpack;
	}

	@Override
	public void readFromNBT(NBTTagCompound tag) {
		super.readFromNBT(tag);
		if (tag.hasKey("backpack")) {
			backpack = ItemStack.loadItemStackFromNBT(tag.getCompoundTag("backpack"));
		} else {
			backpack = null;
		}
	}

	@Override
	public void writeToNBT(NBTTagCompound tag) {
		super.writeToNBT(tag);
		if (backpack != null) {
			NBTTagCompound backpackTag = new NBTTagCompound();
			backpack.writeToNBT(backpackTag);
			tag.setTag("backpack", backpackTag);
		}
	}
}
