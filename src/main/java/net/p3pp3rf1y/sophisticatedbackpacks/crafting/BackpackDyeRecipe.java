package net.p3pp3rf1y.sophisticatedbackpacks.crafting;

import net.minecraft.entity.passive.EntitySheep;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemDye;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.world.World;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackItem;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.init.ModItems;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Dyes a backpack: dyes in columns left of the backpack tint the cloth, right of it the trim, and in
 * the same column both.
 */
public class BackpackDyeRecipe implements IRecipe {
	@Override
	public boolean matches(InventoryCrafting inv, World world) {
		boolean backpackPresent = false;
		boolean dyePresent = false;
		for (int i = 0; i < inv.getSizeInventory(); i++) {
			ItemStack stack = inv.getStackInSlot(i);
			if (stack == null) {
				continue;
			}
			if (stack.getItem() instanceof BackpackItem) {
				if (backpackPresent) {
					return false;
				}
				backpackPresent = true;
			} else if (stack.getItem() instanceof ItemDye) {
				dyePresent = true;
			} else {
				return false;
			}
		}
		return backpackPresent && dyePresent;
	}

	@Override
	public ItemStack getCraftingResult(InventoryCrafting inv) {
		int width = inv.getSizeInventory() == 4 ? 2 : 3;
		Map<Integer, List<float[]>> columnDyes = new HashMap<Integer, List<float[]>>();
		int backpackColumn = -1;
		ItemStack backpack = null;

		for (int slot = 0; slot < inv.getSizeInventory(); slot++) {
			ItemStack stack = inv.getStackInSlot(slot);
			if (stack == null) {
				continue;
			}
			int column = slot % width;
			if (stack.getItem() instanceof BackpackItem) {
				backpack = stack;
				backpackColumn = column;
			} else if (stack.getItem() instanceof ItemDye) {
				float[] dyeRgb = EntitySheep.fleeceColorTable[stack.getItemDamage() % EntitySheep.fleeceColorTable.length];
				List<float[]> dyes = columnDyes.get(column);
				if (dyes == null) {
					dyes = new ArrayList<float[]>();
					columnDyes.put(column, dyes);
				}
				dyes.add(dyeRgb);
			}
		}
		if (backpack == null) {
			return null;
		}

		ItemStack result = backpack.copy();
		BackpackWrapper wrapper = new BackpackWrapper(result);
		List<float[]> clothDyes = new ArrayList<float[]>();
		List<float[]> trimDyes = new ArrayList<float[]>();
		for (Map.Entry<Integer, List<float[]>> entry : columnDyes.entrySet()) {
			if (entry.getKey() <= backpackColumn) {
				clothDyes.addAll(entry.getValue());
			}
			if (entry.getKey() >= backpackColumn) {
				trimDyes.addAll(entry.getValue());
			}
		}
		wrapper.setColors(
				calculateColor(wrapper.getClothColor(), BackpackWrapper.DEFAULT_CLOTH_COLOR, clothDyes),
				calculateColor(wrapper.getBorderColor(), BackpackWrapper.DEFAULT_BORDER_COLOR, trimDyes));
		return result;
	}

	public static int calculateColor(int baseColor, int defaultColor, List<float[]> dyes) {
		if (dyes.isEmpty()) {
			return baseColor;
		}
		int[] rgb = new int[3];
		int sumMaxComponent = 0;
		int numberOfColors = 0;
		if (baseColor != defaultColor) {
			int baseRed = (baseColor >> 16) & 255;
			int baseGreen = (baseColor >> 8) & 255;
			int baseBlue = baseColor & 255;
			sumMaxComponent += Math.max(baseRed, Math.max(baseGreen, baseBlue));
			rgb[0] += baseRed;
			rgb[1] += baseGreen;
			rgb[2] += baseBlue;
			numberOfColors++;
		}
		for (float[] dyeRgb : dyes) {
			int dyeRed = (int) (dyeRgb[0] * 255.0F);
			int dyeGreen = (int) (dyeRgb[1] * 255.0F);
			int dyeBlue = (int) (dyeRgb[2] * 255.0F);
			sumMaxComponent += Math.max(dyeRed, Math.max(dyeGreen, dyeBlue));
			rgb[0] += dyeRed;
			rgb[1] += dyeGreen;
			rgb[2] += dyeBlue;
			numberOfColors++;
		}
		int avgRed = rgb[0] / numberOfColors;
		int avgGreen = rgb[1] / numberOfColors;
		int avgBlue = rgb[2] / numberOfColors;
		float avgMaxComponent = (float) sumMaxComponent / (float) numberOfColors;
		float maxAvgComponent = (float) Math.max(avgRed, Math.max(avgGreen, avgBlue));
		avgRed = (int) ((float) avgRed * avgMaxComponent / maxAvgComponent);
		avgGreen = (int) ((float) avgGreen * avgMaxComponent / maxAvgComponent);
		avgBlue = (int) ((float) avgBlue * avgMaxComponent / maxAvgComponent);
		int finalColor = (avgRed << 8) + avgGreen;
		finalColor = (finalColor << 8) + avgBlue;
		return finalColor;
	}

	@Override
	public int getRecipeSize() {
		return 2;
	}

	@Override
	public ItemStack getRecipeOutput() {
		return new ItemStack(ModItems.BACKPACK);
	}
}
