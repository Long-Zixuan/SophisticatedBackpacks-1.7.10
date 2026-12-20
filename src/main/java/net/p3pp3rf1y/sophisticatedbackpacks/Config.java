package net.p3pp3rf1y.sophisticatedbackpacks;

import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.common.config.Property;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * 1.7.10 port of the original ForgeConfigSpec-based config. Keys and defaults match the
 * 1.16.x mod so that behavior (slot counts, filter slot counts, multipliers, ...) is identical.
 */
public class Config {
	private Config() {}

	private static Configuration config;

	public static final Client CLIENT = new Client();
	public static final Common COMMON = new Common();

	public static void init(File configFile) {
		config = new Configuration(configFile);
		config.load();
		CLIENT.load(config);
		COMMON.load(config);
		if (config.hasChanged()) {
			config.save();
		}
	}

	public static void save() {
		if (config != null && config.hasChanged()) {
			config.save();
		}
	}

	// -- unambiguous low-level accessors (category, key) --
	private static Property get(Configuration cfg, String category, String key, String defaultValue, String comment) {
		return cfg.get(category, key, defaultValue, comment);
	}

	private static int getInt(Configuration cfg, String category, String key, int defaultValue, String comment) {
		return cfg.get(category, key, Integer.toString(defaultValue), comment, Property.Type.INTEGER).getInt(defaultValue);
	}

	private static boolean getBoolean(Configuration cfg, String category, String key, boolean defaultValue, String comment) {
		return cfg.get(category, key, Boolean.toString(defaultValue), comment, Property.Type.BOOLEAN).getBoolean(defaultValue);
	}

	private static double getDouble(Configuration cfg, String category, String key, double defaultValue, String comment) {
		return cfg.get(category, key, Double.toString(defaultValue), comment, Property.Type.DOUBLE).getDouble(defaultValue);
	}

	private static String getString(Configuration cfg, String category, String key, String defaultValue, String comment) {
		return cfg.get(category, key, defaultValue, comment).getString();
	}

	private static String[] getStringList(Configuration cfg, String category, String key, String[] defaultValue, String comment) {
		return cfg.get(category, key, defaultValue, comment).getStringList();
	}

	public static class Client {
		public String sortButtonsPosition = "TITLE_LINE_RIGHT";
		public boolean playButtonSound = true;

		void load(Configuration cfg) {
			sortButtonsPosition = getString(cfg, "client", "sortButtonsPosition", sortButtonsPosition,
					"Positions where sort buttons can display to help with conflicts with controls from other mods");
			playButtonSound = getBoolean(cfg, "client", "playButtonSound", playButtonSound,
					"Whether click sound should play when custom buttons are clicked in backpack gui");
		}
	}

	public static class Common {
		private static final String SETTINGS = " Settings";

		public final EnabledItems enabledItems = new EnabledItems();
		public final DisallowedItems disallowedItems = new DisallowedItems();
		public final BackpackConfig leatherBackpack = new BackpackConfig("leatherBackpack", "Leather", 27, 1);
		public final BackpackConfig copperBackpack = new BackpackConfig("copperBackpack", "Copper", 45, 1);
		public final BackpackConfig ironBackpack = new BackpackConfig("ironBackpack", "Iron", 54, 2);
		public final BackpackConfig goldBackpack = new BackpackConfig("goldBackpack", "Gold", 81, 3);
		public final BackpackConfig diamondBackpack = new BackpackConfig("diamondBackpack", "Diamond", 108, 5);
		public final BackpackConfig netheriteBackpack = new BackpackConfig("netheriteBackpack", "Netherite", 120, 7);

		public final FilteredUpgradeConfig compactingUpgrade = new FilteredUpgradeConfig("compactingUpgrade", "Compacting Upgrade", 9, 3);
		public final FilteredUpgradeConfig advancedCompactingUpgrade = new FilteredUpgradeConfig("advancedCompactingUpgrade", "Advanced Compacting Upgrade", 16, 4);
		public final FilteredUpgradeConfig depositUpgrade = new FilteredUpgradeConfig("depositUpgrade", "Deposit Upgrade", 9, 3);
		public final FilteredUpgradeConfig advancedDepositUpgrade = new FilteredUpgradeConfig("advancedDepositUpgrade", "Advanced Deposit Upgrade", 16, 4);
		public final FilteredUpgradeConfig feedingUpgrade = new FilteredUpgradeConfig("feedingUpgrade", "Feeding Upgrade", 9, 3);
		public final FilteredUpgradeConfig advancedFeedingUpgrade = new FilteredUpgradeConfig("advancedFeedingUpgrade", "Advanced Feeding Upgrade", 16, 4);
		public final FilteredUpgradeConfig filterUpgrade = new FilteredUpgradeConfig("filterUpgrade", "Filter Upgrade", 9, 3);
		public final FilteredUpgradeConfig advancedFilterUpgrade = new FilteredUpgradeConfig("advancedFilterUpgrade", "Advanced Filter Upgrade", 16, 4);
		public final MagnetUpgradeConfig magnetUpgrade = new MagnetUpgradeConfig("magnetUpgrade", "Magnet Upgrade", 9, 3, 3);
		public final MagnetUpgradeConfig advancedMagnetUpgrade = new MagnetUpgradeConfig("advancedMagnetUpgrade", "Advanced Magnet Upgrade", 16, 4, 5);
		public final FilteredUpgradeConfig pickupUpgrade = new FilteredUpgradeConfig("pickupUpgrade", "Pickup Upgrade", 9, 3);
		public final FilteredUpgradeConfig advancedPickupUpgrade = new FilteredUpgradeConfig("advancedPickupUpgrade", "Advanced Pickup Upgrade", 16, 4);
		public final FilteredUpgradeConfig refillUpgrade = new FilteredUpgradeConfig("refillUpgrade", "Refill Upgrade", 6, 3);
		public final FilteredUpgradeConfig restockUpgrade = new FilteredUpgradeConfig("restockUpgrade", "Restock Upgrade", 9, 3);
		public final FilteredUpgradeConfig advancedRestockUpgrade = new FilteredUpgradeConfig("advancedRestockUpgrade", "Advanced Restock Upgrade", 16, 4);
		public final FilteredUpgradeConfig voidUpgrade = new FilteredUpgradeConfig("voidUpgrade", "Void Upgrade", 9, 3);
		public final FilteredUpgradeConfig advancedVoidUpgrade = new FilteredUpgradeConfig("advancedVoidUpgrade", "Advanced Void Upgrade", 16, 4);

		public final StackUpgradeConfig stackUpgrade = new StackUpgradeConfig();
		public final CookingUpgradeConfig smeltingUpgrade = new CookingUpgradeConfig("smeltingUpgrade", "Smelting Upgrade");
		public final CookingUpgradeConfig smokingUpgrade = new CookingUpgradeConfig("smokingUpgrade", "Smoking Upgrade");
		public final CookingUpgradeConfig blastingUpgrade = new CookingUpgradeConfig("blastingUpgrade", "Blasting Upgrade");
		public final AutoCookingUpgradeConfig autoSmeltingUpgrade = new AutoCookingUpgradeConfig("autoSmeltingUpgrade", "Auto-Smelting Upgrade");
		public final AutoCookingUpgradeConfig autoSmokingUpgrade = new AutoCookingUpgradeConfig("autoSmokingUpgrade", "Auto-Smoking Upgrade");
		public final AutoCookingUpgradeConfig autoBlastingUpgrade = new AutoCookingUpgradeConfig("autoBlastingUpgrade", "Auto-Blasting Upgrade");
		public final InceptionUpgradeConfig inceptionUpgrade = new InceptionUpgradeConfig();
		public final ToolSwapperUpgradeConfig toolSwapperUpgrade = new ToolSwapperUpgradeConfig();
		public final TankUpgradeConfig tankUpgrade = new TankUpgradeConfig();
		public final BatteryUpgradeConfig batteryUpgrade = new BatteryUpgradeConfig();
		public final PumpUpgradeConfig pumpUpgrade = new PumpUpgradeConfig();
		public final XpPumpUpgradeConfig xpPumpUpgrade = new XpPumpUpgradeConfig();
		public final EntityBackpackAdditionsConfig entityBackpackAdditions = new EntityBackpackAdditionsConfig();
		public final NerfsConfig nerfsConfig = new NerfsConfig();

		public boolean chestLootEnabled = true;
		public boolean itemFluidHandlerEnabled = true;

		void load(Configuration cfg) {
			enabledItems.load(cfg);
			disallowedItems.load(cfg);
			leatherBackpack.load(cfg);
			copperBackpack.load(cfg);
			ironBackpack.load(cfg);
			goldBackpack.load(cfg);
			diamondBackpack.load(cfg);
			netheriteBackpack.load(cfg);
			compactingUpgrade.load(cfg);
			advancedCompactingUpgrade.load(cfg);
			depositUpgrade.load(cfg);
			advancedDepositUpgrade.load(cfg);
			feedingUpgrade.load(cfg);
			advancedFeedingUpgrade.load(cfg);
			filterUpgrade.load(cfg);
			advancedFilterUpgrade.load(cfg);
			magnetUpgrade.load(cfg);
			advancedMagnetUpgrade.load(cfg);
			pickupUpgrade.load(cfg);
			advancedPickupUpgrade.load(cfg);
			refillUpgrade.load(cfg);
			restockUpgrade.load(cfg);
			advancedRestockUpgrade.load(cfg);
			voidUpgrade.load(cfg);
			advancedVoidUpgrade.load(cfg);
			stackUpgrade.load(cfg);
			smeltingUpgrade.load(cfg);
			smokingUpgrade.load(cfg);
			blastingUpgrade.load(cfg);
			autoSmeltingUpgrade.load(cfg);
			autoSmokingUpgrade.load(cfg);
			autoBlastingUpgrade.load(cfg);
			inceptionUpgrade.load(cfg);
			toolSwapperUpgrade.load(cfg);
			tankUpgrade.load(cfg);
			batteryUpgrade.load(cfg);
			pumpUpgrade.load(cfg);
			xpPumpUpgrade.load(cfg);
			entityBackpackAdditions.load(cfg);
			nerfsConfig.load(cfg);

			chestLootEnabled = getBoolean(cfg, "common", "chestLootEnabled", chestLootEnabled,
					"Turns on/off loot added to various vanilla chest loot tables");
			itemFluidHandlerEnabled = getBoolean(cfg, "common", "itemFluidHandlerEnabled", itemFluidHandlerEnabled,
					"Turns on/off item fluid handler of backpack in its item form.");
		}

		public static class BackpackConfig {
			private final String path;
			private final String prefix;
			private final int defaultInventorySlots;
			private final int defaultUpgradeSlots;
			public int inventorySlotCount;
			public int upgradeSlotCount;

			public BackpackConfig(String path, String prefix, int defaultInventorySlots, int defaultUpgradeSlots) {
				this.path = path;
				this.prefix = prefix;
				this.defaultInventorySlots = defaultInventorySlots;
				this.defaultUpgradeSlots = defaultUpgradeSlots;
				this.inventorySlotCount = defaultInventorySlots;
				this.upgradeSlotCount = defaultUpgradeSlots;
			}

			void load(Configuration cfg) {
				inventorySlotCount = getInt(cfg, path, "inventorySlotCount", defaultInventorySlots,
						"Number of inventory slots in the backpack");
				upgradeSlotCount = getInt(cfg, path, "upgradeSlotCount", defaultUpgradeSlots,
						"Number of upgrade slots in the backpack");
			}
		}

		public static class FilteredUpgradeConfig {
			protected final String path;
			protected final String name;
			private final int defaultFilterSlots;
			private final int defaultSlotsInRow;
			public int filterSlots;
			public int slotsInRow;

			public FilteredUpgradeConfig(String path, String name, int defaultFilterSlots, int defaultSlotsInRow) {
				this.path = path;
				this.name = name;
				this.defaultFilterSlots = defaultFilterSlots;
				this.defaultSlotsInRow = defaultSlotsInRow;
				this.filterSlots = defaultFilterSlots;
				this.slotsInRow = defaultSlotsInRow;
			}

			void load(Configuration cfg) {
				filterSlots = getInt(cfg, path, "filterSlots", defaultFilterSlots, "Number of " + name + "'s filter slots");
				slotsInRow = getInt(cfg, path, "slotsInRow", defaultSlotsInRow, "Number of filter slots displayed in a row");
			}
		}

		public static class MagnetUpgradeConfig extends FilteredUpgradeConfig {
			private final int defaultMagnetRange;
			public int magnetRange;

			public MagnetUpgradeConfig(String path, String name, int defaultFilterSlots, int defaultSlotsInRow, int defaultMagnetRange) {
				super(path, name, defaultFilterSlots, defaultSlotsInRow);
				this.defaultMagnetRange = defaultMagnetRange;
				this.magnetRange = defaultMagnetRange;
			}

			@Override
			void load(Configuration cfg) {
				super.load(cfg);
				magnetRange = getInt(cfg, path, "magnetRange", defaultMagnetRange, "Range around backpack in blocks at which magnet will pickup items");
			}
		}

		public static class CookingUpgradeConfig {
			protected final String path;
			private final String name;
			public double cookingSpeedMultiplier = 1.0D;
			public double fuelEfficiencyMultiplier = 1.0D;

			public CookingUpgradeConfig(String path, String name) {
				this.path = path;
				this.name = name;
			}

			void load(Configuration cfg) {
				cookingSpeedMultiplier = getDouble(cfg, path, "smeltingSpeedMultiplier", 1.0D,
						"Smelting speed multiplier (1.0 equals speed at which vanilla furnace smelts items)");
				fuelEfficiencyMultiplier = getDouble(cfg, path, "fuelEfficiencyMultiplier", 1.0D,
						"Fuel efficiency multiplier (1.0 equals speed at which it's used in vanilla furnace)");
			}
		}

		public static class AutoCookingUpgradeConfig extends CookingUpgradeConfig {
			public int inputFilterSlots = 8;
			public int inputFilterSlotsInRow = 4;
			public int fuelFilterSlots = 4;
			public int fuelFilterSlotsInRow = 4;

			public AutoCookingUpgradeConfig(String path, String name) {
				super(path, name);
			}

			@Override
			void load(Configuration cfg) {
				super.load(cfg);
				inputFilterSlots = getInt(cfg, path, "inputFilterSlots", 8, "Number of input filter slots");
				inputFilterSlotsInRow = getInt(cfg, path, "inputFilterSlotsInRow", 4, "Number of input filter slots displayed in a row");
				fuelFilterSlots = getInt(cfg, path, "fuelFilterSlots", 4, "Number of fuel filter slots");
				fuelFilterSlotsInRow = getInt(cfg, path, "fuelFilterSlotsInRow", 4, "Number of fuel filter slots displayed in a row");
			}
		}

		public static class InceptionUpgradeConfig {
			public boolean upgradesUseInventoriesOfBackpacksInBackpack = true;
			public boolean upgradesInContainedBackpacksAreFunctional = true;

			void load(Configuration cfg) {
				upgradesUseInventoriesOfBackpacksInBackpack = getBoolean(cfg, "inceptionUpgrade", "upgradesUseInventoriesOfBackpacksInBackpack", true,
						"Allows / Disallows backpack upgrades to work with inventories of Backpacks in the Backpack with Inception Upgrade");
				upgradesInContainedBackpacksAreFunctional = getBoolean(cfg, "inceptionUpgrade", "upgradesInContainedBackpacksAreFunctional", true,
						"Allows / Disallows upgrades to be functional even when they are in Backpacks in the inventory of Backpack with Inception Upgrade");
			}
		}

		public static class ToolSwapperUpgradeConfig {
			public int slotsInRow = 4;

			void load(Configuration cfg) {
				slotsInRow = getInt(cfg, "toolSwapperUpgrade", "slotsInRow", 4, "Number of tool filter slots displayed in a row");
			}
		}

		public static class TankUpgradeConfig {
			public int capacityPerSlotRow = 4000;
			public double stackMultiplierRatio = 1.0D;
			public int autoFillDrainContainerCooldown = 20;
			public int maxInputOutput = 20;

			void load(Configuration cfg) {
				capacityPerSlotRow = getInt(cfg, "tankUpgrade", "capacityPerSlotRow", 4000, "Capacity in mB the tank upgrade will have per row of backpack slots");
				stackMultiplierRatio = getDouble(cfg, "tankUpgrade", "stackMultiplierRatio", 1.0D, "Ratio applied to inventory stack multiplier before applied to tank capacity");
				autoFillDrainContainerCooldown = getInt(cfg, "tankUpgrade", "autoFillDrainContainerCooldown", 20, "Cooldown between fill/drain actions done on fluid containers in tank slots");
				maxInputOutput = getInt(cfg, "tankUpgrade", "maxInputOutput", 20, "How much mB can be transferred in / out per operation");
			}
		}

		public static class BatteryUpgradeConfig {
			public int energyPerSlotRow = 10000;
			public double stackMultiplierRatio = 1.0D;
			public int maxInputOutput = 20;

			void load(Configuration cfg) {
				energyPerSlotRow = getInt(cfg, "batteryUpgrade", "energyPerSlotRow", 10000, "Energy in FE the battery upgrade will have per row of backpack slots");
				stackMultiplierRatio = getDouble(cfg, "batteryUpgrade", "stackMultiplierRatio", 1.0D, "Ratio applied to inventory stack multiplier before applied to max energy");
				maxInputOutput = getInt(cfg, "batteryUpgrade", "maxInputOutput", 20, "How much FE can be transferred in / out per operation");
			}
		}

		public static class PumpUpgradeConfig {
			public int filterSlots = 4;
			public int maxInputOutput = 20;
			public double stackMultiplierRatio = 1.0D;

			void load(Configuration cfg) {
				filterSlots = getInt(cfg, "pumpUpgrade", "filterSlots", 4, "Number of fluid filter slots");
				maxInputOutput = getInt(cfg, "pumpUpgrade", "maxInputOutput", 20, "How much mB can be transferred in / out per operation");
				stackMultiplierRatio = getDouble(cfg, "pumpUpgrade", "stackMultiplierRatio", 1.0D, "Ratio applied to inventory stack multiplier before applied to max input/output");
			}
		}

		public static class XpPumpUpgradeConfig {
			public boolean mendingOn = true;
			public int maxXpPointsPerMending = 5;

			void load(Configuration cfg) {
				mendingOn = getBoolean(cfg, "xpPumpUpgrade", "mendingOn", true, "Whether xp pump can mend items with mending");
				maxXpPointsPerMending = getInt(cfg, "xpPumpUpgrade", "maxXpPointsPerMending", 5, "How many experience points at a maximum would be used to mend an item per operation");
			}
		}

		public static class StackUpgradeConfig {
			private String[] nonStackableItemsList = new String[0];

			void load(Configuration cfg) {
				nonStackableItemsList = getStringList(cfg, "stackUpgrade", "nonStackableItems", new String[0],
						"List of items that are not supposed to stack in backpack even when stack upgrade is inserted. Item registry names are expected here.");
			}

			public String[] getNonStackableItems() {
				return nonStackableItemsList;
			}
		}

		public static class EnabledItems {
			private String[] itemsEnableList = new String[0];

			void load(Configuration cfg) {
				itemsEnableList = getStringList(cfg, "common", "enabledItems", new String[0],
						"Disable / enable any items here (disables their recipes). Format: name:true or name:false");
			}

			public boolean isItemEnabled(String itemRegistryName) {
				for (String itemEnabled : itemsEnableList) {
					String[] data = itemEnabled.split(":");
					if (data.length == 2 && data[0].equals(itemRegistryName)) {
						return Boolean.parseBoolean(data[1]);
					}
				}
				return true;
			}
		}

		public static class DisallowedItems {
			private String[] disallowedItemsList = new String[0];

			void load(Configuration cfg) {
				disallowedItemsList = getStringList(cfg, "common", "disallowedItems", new String[0],
						"List of items that are not allowed to be put in backpacks - e.g. \"minecraft:shulker_box\"");
			}

			public String[] getDisallowedItems() {
				return disallowedItemsList;
			}
		}

		public static class NerfsConfig {
			public boolean tooManyBackpacksSlowness = false;
			public int maxNumberOfBackpacks = 3;
			public double slownessLevelsPerAdditionalBackpack = 1.0D;

			void load(Configuration cfg) {
				tooManyBackpacksSlowness = getBoolean(cfg, "nerfs", "tooManyBackpacksSlowness", false,
						"Determines if too many backpacks in player's inventory cause slowness to the player");
				maxNumberOfBackpacks = getInt(cfg, "nerfs", "maxNumberOfBackpacks", 3, "Maximum number of backpacks in player's inventory that will not cause slowness");
				slownessLevelsPerAdditionalBackpack = getDouble(cfg, "nerfs", "slownessLevelsPerAdditionalBackpack", 1.0D,
						"Ratio of slowness levels per every backpack above the maximum number allowed");
			}
		}

		public static class EntityBackpackAdditionsConfig {
			public double chance = 0.01D;
			public boolean addLoot = true;
			public boolean buffWithPotionEffects = true;
			public boolean buffHealth = true;
			public boolean equipWithArmor = true;
			public boolean playJukebox = true;
			public double backpackDropChance = 0.085D;
			public double lootingChanceIncreasePerLevel = 0.01D;
			private String[] entityLootTableList = new String[0];
			private String[] discBlockList = new String[0];

			void load(Configuration cfg) {
				chance = getDouble(cfg, "entityBackpackAdditions", "chance", 0.01D, "Chance of an entity spawning with Backpack");
				addLoot = getBoolean(cfg, "entityBackpackAdditions", "addLoot", true, "Turns on/off addition of loot into backpacks");
				buffWithPotionEffects = getBoolean(cfg, "entityBackpackAdditions", "buffWithPotionEffects", true, "Turns on/off buffing the entity that wears backpack with potion effects");
				buffHealth = getBoolean(cfg, "entityBackpackAdditions", "buffHealth", true, "Turns on/off buffing the entity that wears backpack with additional health");
				equipWithArmor = getBoolean(cfg, "entityBackpackAdditions", "equipWithArmor", true, "Turns on/off equipping the entity that wears backpack with armor");
				entityLootTableList = getStringList(cfg, "entityBackpackAdditions", "entityLootTableList", getDefaultEntityLootTableList(),
						"Map of entities that can spawn with backpack and related loot categories in format of \"EntityName|LootCategory\"");
				discBlockList = getStringList(cfg, "entityBackpackAdditions", "discBlockList", getDefaultDiscBlockList(),
						"List of music discs that are not supposed to be played by entities");
				playJukebox = getBoolean(cfg, "entityBackpackAdditions", "playJukebox", true, "Turns on/off a chance that the entity that wears backpack gets jukebox upgrade and plays a music disc.");
				backpackDropChance = getDouble(cfg, "entityBackpackAdditions", "backpackDropChance", 0.085D, "Chance of mob dropping backpack when killed by player");
				lootingChanceIncreasePerLevel = getDouble(cfg, "entityBackpackAdditions", "lootingChanceIncreasePerLevel", 0.01D, "Chance increase per looting level of mob dropping backpack");
			}

			public String[] getEntityLootTableList() {
				return entityLootTableList;
			}

			public String[] getDiscBlockList() {
				return discBlockList;
			}

			private static String[] getDefaultDiscBlockList() {
				return new String[] {"botania:record_gaia_1", "botania:record_gaia_2"};
			}

			private static String[] getDefaultEntityLootTableList() {
				// 1.7.10 ChestGenHooks categories (see net.minecraftforge.common.ChestGenHooks)
				List<String> list = new ArrayList<String>();
				list.add("Creeper|pyramidDesertyChest");
				list.add("Enderman|endCityTreasureChest");
				list.add("Skeleton|dungeonChest");
				list.add("Witch|dungeonChest");
				list.add("WitherSkeleton|netherBridgeChest");
				list.add("Zombie|dungeonChest");
				list.add("ZombieVillager|villageBlacksmith");
				list.add("PigZombie|netherBridgeChest");
				return list.toArray(new String[0]);
			}
		}
	}
}
