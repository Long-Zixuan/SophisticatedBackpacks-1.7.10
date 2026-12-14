package net.p3pp3rf1y.sophisticatedbackpacks.upgrades;

/**
 * Identifies each upgrade kind. The {@link #getName()} value matches the item registry name used
 * by the original 1.16.x mod so that NBT, config and networking keys stay compatible.
 */
public enum UpgradeType {
	PICKUP("pickup"),
	ADVANCED_PICKUP("advanced_pickup"),
	FILTER("filter"),
	ADVANCED_FILTER("advanced_filter"),
	MAGNET("magnet"),
	ADVANCED_MAGNET("advanced_magnet"),
	FEEDING("feeding"),
	ADVANCED_FEEDING("advanced_feeding"),
	COMPACTING("compacting"),
	ADVANCED_COMPACTING("advanced_compacting"),
	VOID("void"),
	ADVANCED_VOID("advanced_void"),
	RESTOCK("restock"),
	ADVANCED_RESTOCK("advanced_restock"),
	DEPOSIT("deposit"),
	ADVANCED_DEPOSIT("advanced_deposit"),
	REFILL("refill"),
	INCEPTION("inception"),
	EVERLASTING("everlasting"),
	SMELTING("smelting"),
	AUTO_SMELTING("auto_smelting"),
	SMOKING("smoking"),
	AUTO_SMOKING("auto_smoking"),
	BLASTING("blasting"),
	AUTO_BLASTING("auto_blasting"),
	CRAFTING("crafting"),
	STONECUTTER("stonecutter"),
	STACK_TIER_1("stack_tier_1"),
	STACK_TIER_2("stack_tier_2"),
	STACK_TIER_3("stack_tier_3"),
	STACK_TIER_4("stack_tier_4"),
	JUKEBOX("jukebox"),
	TOOL_SWAPPER("tool_swapper"),
	ADVANCED_TOOL_SWAPPER("advanced_tool_swapper"),
	TANK("tank"),
	BATTERY("battery"),
	PUMP("pump"),
	ADVANCED_PUMP("advanced_pump"),
	XP_PUMP("xp_pump");

	private final String name;

	UpgradeType(String name) {
		this.name = name;
	}

	public String getName() {
		return name;
	}
}
