package net.p3pp3rf1y.sophisticatedbackpacks.compat;

import cpw.mods.fml.common.Loader;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.p3pp3rf1y.sophisticatedbackpacks.SophisticatedBackpacks;
import net.p3pp3rf1y.sophisticatedbackpacks.util.RegistryHelper;

import java.lang.reflect.Method;

/**
 * Soft-dependency integration with "Et Futurum Requiem" (mod id {@code etfuturum}), the
 * 1.7.10 backport mod that provides netherite, the smithing table, blast furnace, smoker and
 * stonecutter.
 *
 * <p>Everything here is optional: the mod runs fine without Et Futurum Requiem. Where a block or
 * item is missing, the corresponding recipe is simply skipped and the smithing-table recipe is
 * not registered.</p>
 */
public final class EtFuturumCompat {
	public static final String MOD_ID = "etfuturum";

	private EtFuturumCompat() {}

	public static boolean isLoaded() {
		return Loader.isModLoaded(MOD_ID);
	}

	public static Item getNetheriteIngot() {
		return RegistryHelper.findItem(MOD_ID, "netherite_ingot");
	}

	public static Block getSmithingTable() {
		return RegistryHelper.findBlock(MOD_ID, "smithing_table");
	}

	public static Block getBlastFurnace() {
		return RegistryHelper.findBlock(MOD_ID, "blast_furnace");
	}

	public static Block getSmoker() {
		return RegistryHelper.findBlock(MOD_ID, "smoker");
	}

	public static Block getStonecutter() {
		return RegistryHelper.findBlock(MOD_ID, "stonecutter");
	}

	public static Block getNetheriteBlock() {
		return RegistryHelper.findBlock(MOD_ID, "netherite_block");
	}

	public static Item getEndCrystal() {
		return RegistryHelper.findItem(MOD_ID, "end_crystal");
	}

	/**
	 * Registers a smithing-table recipe on Et Futurum Requiem's smithing table through reflection so
	 * that no compile-time dependency exists. The material ("ingotNetherite") is matched by OreDict;
	 * the tool slot is the item to upgrade. NBT (backpack contents) is copied to the result.
	 *
	 * @return true if the recipe was registered successfully
	 */
	public static boolean registerSmithingRecipe(ItemStack result, String materialOreDict, ItemStack tool) {
		if (!isLoaded()) {
			return false;
		}
		try {
			Class<?> recipesClass = Class.forName("ganymedes01.etfuturum.recipes.SmithingTableRecipes");
			Object instance = recipesClass.getMethod("getInstance").invoke(null);
			Method addRecipe = recipesClass.getMethod("addRecipe", ItemStack.class, Object.class, Object.class);
			addRecipe.invoke(instance, result, materialOreDict, tool);
			return true;
		} catch (ClassNotFoundException e) {
			// Older Et Futurum Requiem without the functional smithing table.
			SophisticatedBackpacks.LOGGER.warn("Et Futurum Requiem detected but SmithingTableRecipes is not available; netherite backpack smithing recipe not registered.");
		} catch (Exception e) {
			SophisticatedBackpacks.LOGGER.warn("Failed to register netherite backpack smithing recipe with Et Futurum Requiem.", e);
		}
		return false;
	}
}
