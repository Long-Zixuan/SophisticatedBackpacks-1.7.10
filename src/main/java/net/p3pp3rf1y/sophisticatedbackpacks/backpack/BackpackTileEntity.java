package net.p3pp3rf1y.sophisticatedbackpacks.backpack;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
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

	/** Syncs the contained backpack item to clients (needed for rendering and for opening the GUI). */
	@Override
	public Packet getDescriptionPacket() {
		NBTTagCompound tag = new NBTTagCompound();
		writeToNBT(tag);
		return new S35PacketUpdateTileEntity(xCoord, yCoord, zCoord, 1, tag);
	}

	@Override
	public void onDataPacket(NetworkManager net, S35PacketUpdateTileEntity packet) {
		readFromNBT(packet.func_148857_g());
		if (worldObj != null) {
			worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
		}
	}
}
