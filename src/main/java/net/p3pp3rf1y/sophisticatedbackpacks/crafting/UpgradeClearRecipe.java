package net.p3pp3rf1y.sophisticatedbackpacks.crafting;

import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.world.World;
import net.p3pp3rf1y.sophisticatedbackpacks.init.ModItems;
import net.p3pp3rf1y.sophisticatedbackpacks.upgrades.UpgradeItemBase;

/** Clears the NBT tag of a single upgrade item placed in the crafting grid. */
public class UpgradeClearRecipe implements IRecipe {
	@Override
	public boolean matches(InventoryCrafting inv, World world) {
		boolean upgradePresent = false;
		for (int i = 0; i < inv.getSizeInventory(); i++) {
			ItemStack stack = inv.getStackInSlot(i);
			if (stack != null) {
				if (stack.getItem() instanceof UpgradeItemBase && stack.hasTagCompound() && !upgradePresent) {
					upgradePresent = true;
				} else {
					return false;
				}
			}
		}
		return upgradePresent;
	}

	@Override
	public ItemStack getCraftingResult(InventoryCrafting inv) {
		for (int i = 0; i < inv.getSizeInventory(); i++) {
			ItemStack stack = inv.getStackInSlot(i);
			if (stack != null && stack.getItem() instanceof UpgradeItemBase) {
				ItemStack copy = stack.copy();
				copy.setTagCompound(null);
				return copy;
			}
		}
		return null;
	}

	@Override
	public int getRecipeSize() {
		return 1;
	}

	@Override
	public ItemStack getRecipeOutput() {
		return new ItemStack(ModItems.UPGRADE_BASE);
	}
}
