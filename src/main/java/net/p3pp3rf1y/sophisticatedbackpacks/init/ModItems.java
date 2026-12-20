package net.p3pp3rf1y.sophisticatedbackpacks.init;

import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.block.BlockDispenser;
import net.minecraft.item.Item;
import net.p3pp3rf1y.sophisticatedbackpacks.Config;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackDispenseBehavior;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackItem;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackTileEntity;
import net.p3pp3rf1y.sophisticatedbackpacks.upgrades.StackUpgradeItem;
import net.p3pp3rf1y.sophisticatedbackpacks.upgrades.UpgradeItemBase;
import net.p3pp3rf1y.sophisticatedbackpacks.upgrades.UpgradeType;
import net.p3pp3rf1y.sophisticatedbackpacks.util.ItemBase;
import net.p3pp3rf1y.sophisticatedbackpacks.util.RegistryHelper;

public final class ModItems {
	private ModItems() {}

	public static BackpackItem BACKPACK;
	public static BackpackItem COPPER_BACKPACK;
	public static BackpackItem IRON_BACKPACK;
	public static BackpackItem GOLD_BACKPACK;
	public static BackpackItem DIAMOND_BACKPACK;
	public static BackpackItem NETHERITE_BACKPACK;

	public static Item PICKUP_UPGRADE;
	public static Item ADVANCED_PICKUP_UPGRADE;
	public static Item FILTER_UPGRADE;
	public static Item ADVANCED_FILTER_UPGRADE;
	public static Item MAGNET_UPGRADE;
	public static Item ADVANCED_MAGNET_UPGRADE;
	public static Item FEEDING_UPGRADE;
	public static Item ADVANCED_FEEDING_UPGRADE;
	public static Item COMPACTING_UPGRADE;
	public static Item ADVANCED_COMPACTING_UPGRADE;
	public static Item VOID_UPGRADE;
	public static Item ADVANCED_VOID_UPGRADE;
	public static Item RESTOCK_UPGRADE;
	public static Item ADVANCED_RESTOCK_UPGRADE;
	public static Item DEPOSIT_UPGRADE;
	public static Item ADVANCED_DEPOSIT_UPGRADE;
	public static Item REFILL_UPGRADE;
	public static Item INCEPTION_UPGRADE;
	public static Item EVERLASTING_UPGRADE;
	public static Item SMELTING_UPGRADE;
	public static Item AUTO_SMELTING_UPGRADE;
	public static Item SMOKING_UPGRADE;
	public static Item AUTO_SMOKING_UPGRADE;
	public static Item BLASTING_UPGRADE;
	public static Item AUTO_BLASTING_UPGRADE;
	public static Item CRAFTING_UPGRADE;
	public static Item STONECUTTER_UPGRADE;
	public static Item STACK_UPGRADE_TIER_1;
	public static Item STACK_UPGRADE_TIER_2;
	public static Item STACK_UPGRADE_TIER_3;
	public static Item STACK_UPGRADE_TIER_4;
	public static Item JUKEBOX_UPGRADE;
	public static Item TOOL_SWAPPER_UPGRADE;
	public static Item ADVANCED_TOOL_SWAPPER_UPGRADE;
	public static Item TANK_UPGRADE;
	public static Item BATTERY_UPGRADE;
	public static Item PUMP_UPGRADE;
	public static Item ADVANCED_PUMP_UPGRADE;
	public static Item XP_PUMP_UPGRADE;

	public static Item UPGRADE_BASE;

	public static Item RECORD_BADAPPLE;
	public static Item RECORD_DUVET;

	public static void registerItems() {
		Config.Common cfg = Config.COMMON;

		BACKPACK = RegistryHelper.registerItem(
				new BackpackItem("leather", cfg.leatherBackpack.inventorySlotCount, cfg.leatherBackpack.upgradeSlotCount, ModBlocks.BACKPACK), "backpack");
		COPPER_BACKPACK = RegistryHelper.registerItem(
				new BackpackItem("copper", cfg.copperBackpack.inventorySlotCount, cfg.copperBackpack.upgradeSlotCount, ModBlocks.COPPER_BACKPACK), "copper_backpack");
		IRON_BACKPACK = RegistryHelper.registerItem(
				new BackpackItem("iron", cfg.ironBackpack.inventorySlotCount, cfg.ironBackpack.upgradeSlotCount, ModBlocks.IRON_BACKPACK), "iron_backpack");
		GOLD_BACKPACK = RegistryHelper.registerItem(
				new BackpackItem("gold", cfg.goldBackpack.inventorySlotCount, cfg.goldBackpack.upgradeSlotCount, ModBlocks.GOLD_BACKPACK), "gold_backpack");
		DIAMOND_BACKPACK = RegistryHelper.registerItem(
				new BackpackItem("diamond", cfg.diamondBackpack.inventorySlotCount, cfg.diamondBackpack.upgradeSlotCount, ModBlocks.DIAMOND_BACKPACK), "diamond_backpack");
		NETHERITE_BACKPACK = RegistryHelper.registerItem(
				new BackpackItem("netherite", cfg.netheriteBackpack.inventorySlotCount, cfg.netheriteBackpack.upgradeSlotCount, ModBlocks.NETHERITE_BACKPACK, true), "netherite_backpack");

		PICKUP_UPGRADE = registerUpgrade(UpgradeType.PICKUP, "pickup_upgrade");
		ADVANCED_PICKUP_UPGRADE = registerUpgrade(UpgradeType.ADVANCED_PICKUP, "advanced_pickup_upgrade");
		FILTER_UPGRADE = registerUpgrade(UpgradeType.FILTER, "filter_upgrade");
		ADVANCED_FILTER_UPGRADE = registerUpgrade(UpgradeType.ADVANCED_FILTER, "advanced_filter_upgrade");
		MAGNET_UPGRADE = registerUpgrade(UpgradeType.MAGNET, "magnet_upgrade");
		ADVANCED_MAGNET_UPGRADE = registerUpgrade(UpgradeType.ADVANCED_MAGNET, "advanced_magnet_upgrade");
		FEEDING_UPGRADE = registerUpgrade(UpgradeType.FEEDING, "feeding_upgrade");
		ADVANCED_FEEDING_UPGRADE = registerUpgrade(UpgradeType.ADVANCED_FEEDING, "advanced_feeding_upgrade");
		COMPACTING_UPGRADE = registerUpgrade(UpgradeType.COMPACTING, "compacting_upgrade");
		ADVANCED_COMPACTING_UPGRADE = registerUpgrade(UpgradeType.ADVANCED_COMPACTING, "advanced_compacting_upgrade");
		VOID_UPGRADE = registerUpgrade(UpgradeType.VOID, "void_upgrade");
		ADVANCED_VOID_UPGRADE = registerUpgrade(UpgradeType.ADVANCED_VOID, "advanced_void_upgrade");
		RESTOCK_UPGRADE = registerUpgrade(UpgradeType.RESTOCK, "restock_upgrade");
		ADVANCED_RESTOCK_UPGRADE = registerUpgrade(UpgradeType.ADVANCED_RESTOCK, "advanced_restock_upgrade");
		DEPOSIT_UPGRADE = registerUpgrade(UpgradeType.DEPOSIT, "deposit_upgrade");
		ADVANCED_DEPOSIT_UPGRADE = registerUpgrade(UpgradeType.ADVANCED_DEPOSIT, "advanced_deposit_upgrade");
		REFILL_UPGRADE = registerUpgrade(UpgradeType.REFILL, "refill_upgrade");
		INCEPTION_UPGRADE = registerUpgrade(UpgradeType.INCEPTION, "inception_upgrade");
		EVERLASTING_UPGRADE = registerUpgrade(UpgradeType.EVERLASTING, "everlasting_upgrade");
		SMELTING_UPGRADE = registerUpgrade(UpgradeType.SMELTING, "smelting_upgrade");
		AUTO_SMELTING_UPGRADE = registerUpgrade(UpgradeType.AUTO_SMELTING, "auto_smelting_upgrade");
		SMOKING_UPGRADE = registerUpgrade(UpgradeType.SMOKING, "smoking_upgrade");
		AUTO_SMOKING_UPGRADE = registerUpgrade(UpgradeType.AUTO_SMOKING, "auto_smoking_upgrade");
		BLASTING_UPGRADE = registerUpgrade(UpgradeType.BLASTING, "blasting_upgrade");
		AUTO_BLASTING_UPGRADE = registerUpgrade(UpgradeType.AUTO_BLASTING, "auto_blasting_upgrade");
		CRAFTING_UPGRADE = registerUpgrade(UpgradeType.CRAFTING, "crafting_upgrade");
		STONECUTTER_UPGRADE = registerUpgrade(UpgradeType.STONECUTTER, "stonecutter_upgrade");
		STACK_UPGRADE_TIER_1 = RegistryHelper.registerItem(new StackUpgradeItem(UpgradeType.STACK_TIER_1, 2), "stack_upgrade_tier_1");
		STACK_UPGRADE_TIER_2 = RegistryHelper.registerItem(new StackUpgradeItem(UpgradeType.STACK_TIER_2, 4), "stack_upgrade_tier_2");
		STACK_UPGRADE_TIER_3 = RegistryHelper.registerItem(new StackUpgradeItem(UpgradeType.STACK_TIER_3, 8), "stack_upgrade_tier_3");
		STACK_UPGRADE_TIER_4 = RegistryHelper.registerItem(new StackUpgradeItem(UpgradeType.STACK_TIER_4, 16), "stack_upgrade_tier_4");
		JUKEBOX_UPGRADE = registerUpgrade(UpgradeType.JUKEBOX, "jukebox_upgrade");
		TOOL_SWAPPER_UPGRADE = registerUpgrade(UpgradeType.TOOL_SWAPPER, "tool_swapper_upgrade");
		ADVANCED_TOOL_SWAPPER_UPGRADE = registerUpgrade(UpgradeType.ADVANCED_TOOL_SWAPPER, "advanced_tool_swapper_upgrade");
		TANK_UPGRADE = registerUpgrade(UpgradeType.TANK, "tank_upgrade");
		BATTERY_UPGRADE = registerUpgrade(UpgradeType.BATTERY, "battery_upgrade");
		PUMP_UPGRADE = registerUpgrade(UpgradeType.PUMP, "pump_upgrade");
		ADVANCED_PUMP_UPGRADE = registerUpgrade(UpgradeType.ADVANCED_PUMP, "advanced_pump_upgrade");
		XP_PUMP_UPGRADE = registerUpgrade(UpgradeType.XP_PUMP, "xp_pump_upgrade");

		UPGRADE_BASE = RegistryHelper.registerItem(new ItemBase().setStackSize(16), "upgrade_base");

		RECORD_BADAPPLE = RegistryHelper.registerRecord(
				new net.p3pp3rf1y.sophisticatedbackpacks.upgrades.jukebox.ItemCustomRecord("badapple"), "record_badapple",
				"record_badapple");
		RECORD_DUVET = RegistryHelper.registerRecord(
				new net.p3pp3rf1y.sophisticatedbackpacks.upgrades.jukebox.ItemCustomRecord("duvet"), "record_duvet",
				"record_duvet");

		registerDispenseBehaviors();
	}

	private static void registerDispenseBehaviors() {
		BlockDispenser.dispenseBehaviorRegistry.putObject(BACKPACK, new BackpackDispenseBehavior());
		BlockDispenser.dispenseBehaviorRegistry.putObject(COPPER_BACKPACK, new BackpackDispenseBehavior());
		BlockDispenser.dispenseBehaviorRegistry.putObject(IRON_BACKPACK, new BackpackDispenseBehavior());
		BlockDispenser.dispenseBehaviorRegistry.putObject(GOLD_BACKPACK, new BackpackDispenseBehavior());
		BlockDispenser.dispenseBehaviorRegistry.putObject(DIAMOND_BACKPACK, new BackpackDispenseBehavior());
		BlockDispenser.dispenseBehaviorRegistry.putObject(NETHERITE_BACKPACK, new BackpackDispenseBehavior());
	}

	private static Item registerUpgrade(UpgradeType type, String name) {
		return RegistryHelper.registerItem(new UpgradeItemBase(type), name);
	}
}
