package net.p3pp3rf1y.sophisticatedbackpacks.upgrades.compacting;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.ShapedRecipes;

import java.util.HashMap;
import java.util.Map;

/**
 * Derives 2x2 / 3x3 compression recipes by scanning the crafting recipe list for uniform shaped
 * recipes (all inputs identical). This approximates the 1.16 "compacting" recipe category.
 */
public final class CompactingHelper {
	public static class CompactionRecipe {
		public final Item input;
		public final int inputMeta;
		public final ItemStack output;
		public final int size; // 4 or 9

		CompactionRecipe(Item input, int inputMeta, ItemStack output, int size) {
			this.input = input;
			this.inputMeta = inputMeta;
			this.output = output;
			this.size = size;
		}
	}

	private static final Map<Item, CompactionRecipe> RECIPES = new HashMap<Item, CompactionRecipe>();
	private static boolean initialized = false;

	private CompactingHelper() {}

	private static void init() {
		if (initialized) {
			return;
		}
		initialized = true;
		for (Object object : CraftingManager.getInstance().getRecipeList()) {
			if (!(object instanceof ShapedRecipes)) {
				continue;
			}
			ShapedRecipes recipe = (ShapedRecipes) object;
			if (!((recipe.recipeWidth == 2 && recipe.recipeHeight == 2)
					|| (recipe.recipeWidth == 3 && recipe.recipeHeight == 3))) {
				continue;
			}
			Item input = null;
			int meta = -1;
			boolean uniform = true;
			for (ItemStack ingredient : recipe.recipeItems) {
				if (ingredient == null) {
					uniform = false;
					break;
				}
				if (input == null) {
					input = ingredient.getItem();
					meta = ingredient.getItemDamage();
				} else if (input != ingredient.getItem() || meta != ingredient.getItemDamage()) {
					uniform = false;
					break;
				}
			}
			if (uniform && input != null && !RECIPES.containsKey(input)) {
				ItemStack output = recipe.getRecipeOutput();
				if (output != null) {
					RECIPES.put(input, new CompactionRecipe(input, meta, output.copy(), recipe.recipeWidth * recipe.recipeHeight));
				}
			}
		}
	}

	public static CompactionRecipe getRecipe(ItemStack stack) {
		init();
		return stack == null ? null : RECIPES.get(stack.getItem());
	}
}
