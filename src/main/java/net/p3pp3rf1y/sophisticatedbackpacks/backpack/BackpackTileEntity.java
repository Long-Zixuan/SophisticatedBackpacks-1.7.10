package net.p3pp3rf1y.sophisticatedbackpacks.backpack;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.p3pp3rf1y.sophisticatedbackpacks.api.ITickableUpgrade;
import net.p3pp3rf1y.sophisticatedbackpacks.upgrades.UpgradeWrapperBase;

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
	public void updateEntity() {
		if (worldObj == null || worldObj.isRemote || backpack == null) {
			return;
		}
		BackpackWrapper wrapper = new BackpackWrapper(backpack);
		wrapper.setContext(null, worldObj, xCoord, yCoord, zCoord);
		for (UpgradeWrapperBase upgrade : wrapper.getUpgradeHandler().getWrappers()) {
			if (upgrade instanceof ITickableUpgrade && upgrade.isEnabled()) {
				((ITickableUpgrade) upgrade).tick(null, worldObj, xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D);
			}
		}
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
