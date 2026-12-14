package net.p3pp3rf1y.sophisticatedbackpacks.common.gui;

import cpw.mods.fml.common.network.IGuiHandler;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.p3pp3rf1y.sophisticatedbackpacks.SophisticatedBackpacks;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackItem;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackTileEntity;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackWrapper;

public class GuiHandler implements IGuiHandler {
	public static final int BACKPACK_GUI_ID = 0;
	public static final int SETTINGS_GUI_ID = 1;

	@Override
	public Object getServerGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
		if (id == BACKPACK_GUI_ID) {
			BackpackWrapper wrapper = resolveWrapper(player, world, x, y, z);
			return wrapper == null ? null : new BackpackContainer(player.inventory, wrapper);
		}
		return null;
	}

	@Override
	public Object getClientGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
		return SophisticatedBackpacks.proxy.getClientGuiElement(id, player, world, x, y, z);
	}

	public static BackpackWrapper resolveWrapper(EntityPlayer player, World world, int x, int y, int z) {
		if (x == -2) {
			// worn backpack (chest armor slot)
			ItemStack backpack = player.getCurrentArmor(2);
			if (backpack != null && backpack.getItem() instanceof BackpackItem) {
				return new BackpackWrapper(backpack);
			}
			return null;
		}
		if (y < 0) {
			// item context: x = player inventory slot index
			ItemStack backpack = player.inventory.mainInventory[x];
			if (backpack != null && backpack.getItem() instanceof BackpackItem) {
				return new BackpackWrapper(backpack);
			}
			return null;
		}
		// block context
		TileEntity te = world.getTileEntity(x, y, z);
		if (te instanceof BackpackTileEntity && ((BackpackTileEntity) te).getBackpack() != null) {
			return new BackpackWrapper(((BackpackTileEntity) te).getBackpack());
		}
		return null;
	}
}
