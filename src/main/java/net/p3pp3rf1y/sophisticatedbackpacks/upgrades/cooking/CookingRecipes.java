package net.p3pp3rf1y.sophisticatedbackpacks.upgrades.cooking;

import net.minecraft.block.Block;
import net.minecraft.block.BlockOre;
import net.minecraft.item.Item;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.FurnaceRecipes;

import java.util.HashMap;
import java.util.Map;

/**
 * Resolves smelting / smoking / blasting results. Smelting uses the vanilla furnace recipe list;
 * smoking and blasting are derived from it (food -&gt; smoking, ores -&gt; blasting), mirroring the
 * 1.16 data-driven recipe split for 1.7.10.
 */
public final class CookingRecipes {
	private static final Map<Item, ItemStack> SMOKING = new HashMap<Item, ItemStack>();
	private static final Map<Item, ItemStack> BLASTING = new HashMap<Item, ItemStack>();
	private static boolean initialized = false;

	private CookingRecipes() {}

	private static void init() {
		if (initialized) {
			return;
		}
		initialized = true;
		Map<ItemStack, ItemStack> smelting = FurnaceRecipes.smelting().getSmeltingList();
		for (Map.Entry<ItemStack, ItemStack> entry : smelting.entrySet()) {
			ItemStack input = entry.getKey();
			if (input == null) {
				continue;
			}
			Item item = input.getItem();
			if (item instanceof ItemFood) {
				SMOKING.put(item, entry.getValue());
			}
			Block block = Block.getBlockFromItem(item);
			if (block instanceof BlockOre) {
				BLASTING.put(item, entry.getValue());
			}
		}
	}

	public static ItemStack getSmeltingResult(ItemStack input) {
		return FurnaceRecipes.smelting().getSmeltingResult(input);
	}

	public static ItemStack getSmokingResult(ItemStack input) {
		init();
		return input == null ? null : SMOKING.get(input.getItem());
	}

	public static ItemStack getBlastingResult(ItemStack input) {
		init();
		return input == null ? null : BLASTING.get(input.getItem());
	}
}
