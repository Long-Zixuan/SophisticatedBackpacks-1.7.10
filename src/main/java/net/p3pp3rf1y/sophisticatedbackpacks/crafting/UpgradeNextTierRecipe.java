package net.p3pp3rf1y.sophisticatedbackpacks.crafting;

import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.oredict.ShapedOreRecipe;
import net.p3pp3rf1y.sophisticatedbackpacks.upgrades.UpgradeItemBase;

/**
 * Shaped recipe for "advanced / next tier" upgrades that preserves the lower-tier upgrade's NBT.
 */
public class UpgradeNextTierRecipe extends ShapedOreRecipe {
	public UpgradeNextTierRecipe(ItemStack result, Object... recipe) {
		super(result, recipe);
	}

	@Override
	public ItemStack getCraftingResult(InventoryCrafting inv) {
		ItemStack result = super.getCraftingResult(inv).copy();
		for (int i = 0; i < inv.getSizeInventory(); i++) {
			ItemStack stack = inv.getStackInSlot(i);
			if (stack != null && stack.getItem() instanceof UpgradeItemBase && stack.hasTagCompound()) {
				result.setTagCompound((NBTTagCompound) stack.getTagCompound().copy());
				break;
			}
		}
		return result;
	}
}
