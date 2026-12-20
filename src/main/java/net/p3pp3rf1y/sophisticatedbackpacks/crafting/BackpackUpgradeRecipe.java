package net.p3pp3rf1y.sophisticatedbackpacks.crafting;

import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.oredict.ShapedOreRecipe;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackItem;

/**
 * Shaped recipe for upgrading a backpack (leather-&gt;copper-&gt;iron-&gt;gold-&gt;diamond) that preserves the
 * source backpack's NBT (contents, colors, settings) on the result.
 */
public class BackpackUpgradeRecipe extends ShapedOreRecipe {
	public BackpackUpgradeRecipe(ItemStack result, Object... recipe) {
		super(result, recipe);
	}

	@Override
	public ItemStack getCraftingResult(InventoryCrafting inv) {
		ItemStack result = super.getCraftingResult(inv).copy();
		for (int i = 0; i < inv.getSizeInventory(); i++) {
			ItemStack stack = inv.getStackInSlot(i);
			if (stack != null && stack.getItem() instanceof BackpackItem && stack.hasTagCompound()) {
				result.setTagCompound((NBTTagCompound) stack.getTagCompound().copy());
				break;
			}
		}
		return result;
	}
}
