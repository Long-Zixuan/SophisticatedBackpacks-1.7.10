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
		BackpackWrapper wrapper = findWrapper(player, world, x, y, z);
		if (wrapper != null) {
			wrapper.setContext(player, world, x, y, z);
		}
		return wrapper;
	}

	private static BackpackWrapper findWrapper(EntityPlayer player, World world, int x, int y, int z) {
		ItemStack stack = findItemStack(player, world, x, y, z);
		if (stack == null) {
			return null;
		}
		return new BackpackWrapper(stack);
	}

	/** Resolves the current backpack ItemStack for the given GUI context (worn / item / block). */
	public static ItemStack findItemStack(EntityPlayer player, World world, int x, int y, int z) {
		if (x == -2) {
			// worn backpack (chest armor slot)
			ItemStack backpack = player.getCurrentArmor(2);
			return backpack != null && backpack.getItem() instanceof BackpackItem ? backpack : null;
		}
		if (y < 0) {
			// item context: x = player inventory slot index
			ItemStack backpack = player.inventory.mainInventory[x];
			return backpack != null && backpack.getItem() instanceof BackpackItem ? backpack : null;
		}
		// block context
		TileEntity te = world.getTileEntity(x, y, z);
		if (te instanceof BackpackTileEntity) {
			ItemStack backpack = ((BackpackTileEntity) te).getBackpack();
			return backpack;
		}
		return null;
	}
}
