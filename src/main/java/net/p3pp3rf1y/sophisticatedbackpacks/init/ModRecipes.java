package net.p3pp3rf1y.sophisticatedbackpacks.init;

import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.RecipeSorter;
import net.minecraftforge.oredict.ShapedOreRecipe;
import net.p3pp3rf1y.sophisticatedbackpacks.compat.EtFuturumCompat;
import net.p3pp3rf1y.sophisticatedbackpacks.crafting.BackpackDyeRecipe;
import net.p3pp3rf1y.sophisticatedbackpacks.crafting.BackpackUpgradeRecipe;
import net.p3pp3rf1y.sophisticatedbackpacks.crafting.UpgradeClearRecipe;
import net.p3pp3rf1y.sophisticatedbackpacks.crafting.UpgradeNextTierRecipe;

/**
 * All crafting recipes. Mirrors the original 1.16.x recipe provider, with these differences:
 * <ul>
 *   <li>Netherite backpack is crafted on Et Futurum Requiem's smithing table (diamond backpack + netherite ingot).</li>
 *   <li>Smoking upgrade uses Et Futurum Requiem's smoker; blasting upgrade uses its blast furnace.</li>
 *   <li>The "from smelting upgrade" alternative recipes for smoking/blasting (and auto variants) are removed.</li>
 *   <li>Stonecutter, netherite block and end crystal recipes are soft-gated on Et Futurum Requiem.</li>
 * </ul>
 */
public final class ModRecipes {
	private ModRecipes() {}

	public static void init() {
		RecipeSorter.register("sophisticatedbackpacks:backpack_upgrade", BackpackUpgradeRecipe.class,
				RecipeSorter.Category.SHAPED, "after:minecraft:shaped");
		RecipeSorter.register("sophisticatedbackpacks:upgrade_next_tier", UpgradeNextTierRecipe.class,
				RecipeSorter.Category.SHAPED, "after:minecraft:shaped");
		RecipeSorter.register("sophisticatedbackpacks:upgrade_clear", UpgradeClearRecipe.class,
				RecipeSorter.Category.SHAPED, "after:minecraft:shaped");
		RecipeSorter.register("sophisticatedbackpacks:backpack_dye", BackpackDyeRecipe.class,
				RecipeSorter.Category.SHAPED, "after:minecraft:shaped");

		// -- backpacks --
		addBackpack(new ItemStack(ModItems.BACKPACK),
				"SLS", "SCS", "LLL",
				'L', "leather", 'C', "chestWood", 'S', Items.string);
		// copper uses the OreDictionary "ingotCopper" entry, so it works with any mod that adds a
		// copper ingot (IC2, Thermal Expansion, Forestry, Tinker's Construct, Et Futurum, ...). The
		// recipe is simply unmatched when no such mod is present, so the mod stays decoupled.
		addBackpack(new ItemStack(ModItems.COPPER_BACKPACK),
				"CCC", "CBC", "CCC",
				'C', "ingotCopper", 'B', ModItems.BACKPACK);
		addBackpack(new ItemStack(ModItems.IRON_BACKPACK),
				"III", "IBI", "III",
				'I', "ingotIron", 'B', ModItems.BACKPACK);
		addBackpack(new ItemStack(ModItems.IRON_BACKPACK),
				" I ", "IBI", " I ",
				'I', "ingotIron", 'B', ModItems.COPPER_BACKPACK);
		addBackpack(new ItemStack(ModItems.GOLD_BACKPACK),
				"GGG", "GBG", "GGG",
				'G', "ingotGold", 'B', ModItems.IRON_BACKPACK);
		addBackpack(new ItemStack(ModItems.DIAMOND_BACKPACK),
				"DDD", "DBD", "DDD",
				'D', "gemDiamond", 'B', ModItems.GOLD_BACKPACK);
		registerNetheriteBackpackRecipe();

		// -- upgrade base --
		add(new ItemStack(ModItems.UPGRADE_BASE),
				"SIS", "ILI", "SIS",
				'L', "leather", 'I', "ingotIron", 'S', Items.string);

		// -- pickup --
		add(new ItemStack(ModItems.PICKUP_UPGRADE),
				" P ", "SBS", "RRR",
				'B', ModItems.UPGRADE_BASE, 'R', "dustRedstone", 'S', Items.string, 'P', Blocks.sticky_piston);
		addTier(new ItemStack(ModItems.ADVANCED_PICKUP_UPGRADE),
				" D ", "GPG", "RRR",
				'D', "gemDiamond", 'G', "ingotGold", 'R', "dustRedstone", 'P', ModItems.PICKUP_UPGRADE);

		// -- filter --
		add(new ItemStack(ModItems.FILTER_UPGRADE),
				"RSR", "SBS", "RSR",
				'B', ModItems.UPGRADE_BASE, 'R', "dustRedstone", 'S', Items.string);
		addTier(new ItemStack(ModItems.ADVANCED_FILTER_UPGRADE),
				"GPG", "RRR",
				'G', "ingotGold", 'R', "dustRedstone", 'P', ModItems.FILTER_UPGRADE);

		// -- magnet --
		addTier(new ItemStack(ModItems.MAGNET_UPGRADE),
				"EIE", "IPI", "R L",
				'E', Items.ender_pearl, 'I', "ingotIron", 'R', "dustRedstone", 'L', "gemLapis", 'P', ModItems.PICKUP_UPGRADE);
		addTier(new ItemStack(ModItems.ADVANCED_MAGNET_UPGRADE),
				"EIE", "IPI", "R L",
				'E', Items.ender_pearl, 'I', "ingotIron", 'R', "dustRedstone", 'L', "gemLapis", 'P', ModItems.ADVANCED_PICKUP_UPGRADE);
		addTier(new ItemStack(ModItems.ADVANCED_MAGNET_UPGRADE),
				" D ", "GMG", "RRR",
				'D', "gemDiamond", 'G', "ingotGold", 'R', "dustRedstone", 'M', ModItems.MAGNET_UPGRADE);

		// -- feeding --
		add(new ItemStack(ModItems.FEEDING_UPGRADE),
				" C ", "ABM", " E ",
				'B', ModItems.UPGRADE_BASE, 'C', Items.golden_carrot, 'A', new ItemStack(Items.golden_apple),
				'M', Items.speckled_melon, 'E', Items.ender_pearl);
		addTier(new ItemStack(ModItems.ADVANCED_FEEDING_UPGRADE),
				" D ", "GVG", "RRR",
				'D', "gemDiamond", 'G', "ingotGold", 'R', "dustRedstone", 'V', ModItems.FEEDING_UPGRADE);

		// -- compacting --
		add(new ItemStack(ModItems.COMPACTING_UPGRADE),
				"IPI", "PBP", "RPR",
				'B', ModItems.UPGRADE_BASE, 'I', "ingotIron", 'P', Blocks.piston, 'R', "dustRedstone");
		addTier(new ItemStack(ModItems.ADVANCED_COMPACTING_UPGRADE),
				" D ", "GCG", "RRR",
				'D', "gemDiamond", 'G', "ingotGold", 'R', "dustRedstone", 'C', ModItems.COMPACTING_UPGRADE);

		// -- void --
		add(new ItemStack(ModItems.VOID_UPGRADE),
				" E ", "OBO", "ROR",
				'B', ModItems.UPGRADE_BASE, 'E', Items.ender_pearl, 'O', Blocks.obsidian, 'R', "dustRedstone");
		addTier(new ItemStack(ModItems.ADVANCED_VOID_UPGRADE),
				" D ", "GVG", "RRR",
				'D', "gemDiamond", 'G', "ingotGold", 'R', "dustRedstone", 'V', ModItems.VOID_UPGRADE);

		// -- restock --
		add(new ItemStack(ModItems.RESTOCK_UPGRADE),
				" P ", "IBI", "RCR",
				'B', ModItems.UPGRADE_BASE, 'C', "chestWood", 'I', "ingotIron", 'R', "dustRedstone", 'P', Blocks.sticky_piston);
		addTier(new ItemStack(ModItems.ADVANCED_RESTOCK_UPGRADE),
				" D ", "GVG", "RRR",
				'D', "gemDiamond", 'G', "ingotGold", 'R', "dustRedstone", 'V', ModItems.RESTOCK_UPGRADE);

		// -- deposit --
		add(new ItemStack(ModItems.DEPOSIT_UPGRADE),
				" P ", "IBI", "RCR",
				'B', ModItems.UPGRADE_BASE, 'C', "chestWood", 'I', "ingotIron", 'R', "dustRedstone", 'P', Blocks.piston);
		addTier(new ItemStack(ModItems.ADVANCED_DEPOSIT_UPGRADE),
				" D ", "GVG", "RRR",
				'D', "gemDiamond", 'G', "ingotGold", 'R', "dustRedstone", 'V', ModItems.DEPOSIT_UPGRADE);

		// -- refill --
		add(new ItemStack(ModItems.REFILL_UPGRADE),
				" E ", "IBI", "RCR",
				'B', ModItems.UPGRADE_BASE, 'C', "chestWood", 'I', "ingotIron", 'R', "dustRedstone", 'E', Items.ender_pearl);

		// -- inception --
		add(new ItemStack(ModItems.INCEPTION_UPGRADE),
				"ESE", "DBD", "EDE",
				'B', ModItems.UPGRADE_BASE, 'S', Items.nether_star, 'D', "gemDiamond", 'E', Items.ender_eye);
		registerEverlastingRecipe();

		// -- cooking --
		add(new ItemStack(ModItems.SMELTING_UPGRADE),
				"RIR", "IBI", "RFR",
				'B', ModItems.UPGRADE_BASE, 'R', "dustRedstone", 'I', "ingotIron", 'F', Blocks.furnace);
		addTier(new ItemStack(ModItems.AUTO_SMELTING_UPGRADE),
				"DHD", "RSH", "GHG",
				'D', "gemDiamond", 'G', "ingotGold", 'R', "dustRedstone", 'H', Blocks.hopper, 'S', ModItems.SMELTING_UPGRADE);

		registerSmokingRecipes();
		registerBlastingRecipes();

		// -- crafting --
		add(new ItemStack(ModItems.CRAFTING_UPGRADE),
				" T ", "IBI", " C ",
				'B', ModItems.UPGRADE_BASE, 'C', "chestWood", 'I', "ingotIron", 'T', Blocks.crafting_table);
		registerStonecutterRecipe();

		// -- stack --
		add(new ItemStack(ModItems.STACK_UPGRADE_TIER_1),
				"III", "IBI", "III",
				'B', ModItems.UPGRADE_BASE, 'I', Blocks.iron_block);
		add(new ItemStack(ModItems.STACK_UPGRADE_TIER_2),
				"GGG", "GSG", "GGG",
				'S', ModItems.STACK_UPGRADE_TIER_1, 'G', Blocks.gold_block);
		add(new ItemStack(ModItems.STACK_UPGRADE_TIER_3),
				"DDD", "DSD", "DDD",
				'S', ModItems.STACK_UPGRADE_TIER_2, 'D', Blocks.diamond_block);
		registerStackTier4Recipe();

		// -- jukebox --
		add(new ItemStack(ModItems.JUKEBOX_UPGRADE),
				" J ", "IBI", " R ",
				'B', ModItems.UPGRADE_BASE, 'R', "dustRedstone", 'I', "ingotIron", 'J', Blocks.jukebox);

		// -- tool swapper --
		add(new ItemStack(ModItems.TOOL_SWAPPER_UPGRADE),
				"RWR", "PBA", "ISI",
				'B', ModItems.UPGRADE_BASE, 'S', Items.wooden_shovel, 'P', Items.wooden_pickaxe,
				'A', Items.wooden_axe, 'W', Items.wooden_sword, 'I', "ingotIron", 'R', "dustRedstone");
		addTier(new ItemStack(ModItems.ADVANCED_TOOL_SWAPPER_UPGRADE),
				" D ", "GVG", "RRR",
				'D', "gemDiamond", 'G', "ingotGold", 'R', "dustRedstone", 'V', ModItems.TOOL_SWAPPER_UPGRADE);

		// -- tank / battery / pump --
		addTier(new ItemStack(ModItems.TANK_UPGRADE),
				"GGG", "GBG", "GGG",
				'G', Blocks.glass, 'B', ModItems.UPGRADE_BASE);
		addTier(new ItemStack(ModItems.BATTERY_UPGRADE),
				"GRG", "RBR", "GRG",
				'R', Blocks.redstone_block, 'G', "ingotGold", 'B', ModItems.UPGRADE_BASE);
		addTier(new ItemStack(ModItems.PUMP_UPGRADE),
				"GUG", "PBS", "GUG",
				'U', Items.bucket, 'G', Blocks.glass, 'P', Blocks.piston, 'S', Blocks.sticky_piston, 'B', ModItems.UPGRADE_BASE);
		addTier(new ItemStack(ModItems.ADVANCED_PUMP_UPGRADE),
				"DID", "GPG", "RRR",
				'I', Blocks.dispenser, 'D', "gemDiamond", 'G', "ingotGold", 'R', "dustRedstone", 'P', ModItems.PUMP_UPGRADE);
		addTier(new ItemStack(ModItems.XP_PUMP_UPGRADE),
				"RER", "CPC", "RER",
				'R', "dustRedstone", 'E', Items.ender_eye, 'C', Items.experience_bottle, 'P', ModItems.ADVANCED_PUMP_UPGRADE);

		// special recipes
		GameRegistry.addRecipe(new BackpackDyeRecipe());
		GameRegistry.addRecipe(new UpgradeClearRecipe());
	}

	private static void registerNetheriteBackpackRecipe() {
		if (EtFuturumCompat.getNetheriteIngot() != null) {
			EtFuturumCompat.registerSmithingRecipe(new ItemStack(ModItems.NETHERITE_BACKPACK), "ingotNetherite",
					new ItemStack(ModItems.DIAMOND_BACKPACK));
		}
	}

	private static void registerEverlastingRecipe() {
		Item endCrystal = EtFuturumCompat.getEndCrystal();
		if (endCrystal != null) {
			add(new ItemStack(ModItems.EVERLASTING_UPGRADE),
					"CSC", "SBS", "CSC",
					'B', ModItems.UPGRADE_BASE, 'S', Items.nether_star, 'C', endCrystal);
		}
	}

	private static void registerSmokingRecipes() {
		Block smoker = EtFuturumCompat.getSmoker();
		if (smoker != null) {
			add(new ItemStack(ModItems.SMOKING_UPGRADE),
					"RIR", "IBI", "RSR",
					'B', ModItems.UPGRADE_BASE, 'R', "dustRedstone", 'I', "ingotIron", 'S', smoker);
		}
		addTier(new ItemStack(ModItems.AUTO_SMOKING_UPGRADE),
				"DHD", "RSH", "GHG",
				'D', "gemDiamond", 'G', "ingotGold", 'R', "dustRedstone", 'H', Blocks.hopper, 'S', ModItems.SMOKING_UPGRADE);
	}

	private static void registerBlastingRecipes() {
		Block blastFurnace = EtFuturumCompat.getBlastFurnace();
		if (blastFurnace != null) {
			add(new ItemStack(ModItems.BLASTING_UPGRADE),
					"RIR", "IBI", "RFR",
					'B', ModItems.UPGRADE_BASE, 'R', "dustRedstone", 'I', "ingotIron", 'F', blastFurnace);
		}
		addTier(new ItemStack(ModItems.AUTO_BLASTING_UPGRADE),
				"DHD", "RSH", "GHG",
				'D', "gemDiamond", 'G', "ingotGold", 'R', "dustRedstone", 'H', Blocks.hopper, 'S', ModItems.BLASTING_UPGRADE);
	}

	private static void registerStonecutterRecipe() {
		Block stonecutter = EtFuturumCompat.getStonecutter();
		if (stonecutter != null) {
			add(new ItemStack(ModItems.STONECUTTER_UPGRADE),
					" S ", "IBI", " R ",
					'B', ModItems.UPGRADE_BASE, 'R', "dustRedstone", 'I', "ingotIron", 'S', stonecutter);
		}
	}

	private static void registerStackTier4Recipe() {
		Block netheriteBlock = EtFuturumCompat.getNetheriteBlock();
		if (netheriteBlock != null) {
			add(new ItemStack(ModItems.STACK_UPGRADE_TIER_4),
					"NNN", "NSN", "NNN",
					'S', ModItems.STACK_UPGRADE_TIER_3, 'N', netheriteBlock);
		}
	}

	private static void add(ItemStack result, Object... recipe) {
		GameRegistry.addRecipe(new ShapedOreRecipe(result, recipe));
	}

	private static void addBackpack(ItemStack result, Object... recipe) {
		GameRegistry.addRecipe(new BackpackUpgradeRecipe(result, recipe));
	}

	private static void addTier(ItemStack result, Object... recipe) {
		GameRegistry.addRecipe(new UpgradeNextTierRecipe(result, recipe));
	}
}
