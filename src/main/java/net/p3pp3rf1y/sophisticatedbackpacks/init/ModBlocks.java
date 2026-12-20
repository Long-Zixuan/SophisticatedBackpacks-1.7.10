package net.p3pp3rf1y.sophisticatedbackpacks.init;

import cpw.mods.fml.common.registry.GameRegistry;
import net.p3pp3rf1y.sophisticatedbackpacks.SophisticatedBackpacks;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackBlock;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackTileEntity;
import net.p3pp3rf1y.sophisticatedbackpacks.util.RegistryHelper;

public final class ModBlocks {
	private ModBlocks() {}

	public static BackpackBlock BACKPACK;
	public static BackpackBlock COPPER_BACKPACK;
	public static BackpackBlock IRON_BACKPACK;
	public static BackpackBlock GOLD_BACKPACK;
	public static BackpackBlock DIAMOND_BACKPACK;
	public static BackpackBlock NETHERITE_BACKPACK;

	public static void registerBlocks() {
		BACKPACK = RegistryHelper.registerBlock(new BackpackBlock(), "backpack");
		COPPER_BACKPACK = RegistryHelper.registerBlock(new BackpackBlock(), "copper_backpack");
		IRON_BACKPACK = RegistryHelper.registerBlock(new BackpackBlock(), "iron_backpack");
		GOLD_BACKPACK = RegistryHelper.registerBlock(new BackpackBlock(), "gold_backpack");
		DIAMOND_BACKPACK = RegistryHelper.registerBlock(new BackpackBlock(), "diamond_backpack");
		NETHERITE_BACKPACK = RegistryHelper.registerBlock(new BackpackBlock(), "netherite_backpack");

		GameRegistry.registerTileEntity(BackpackTileEntity.class, SophisticatedBackpacks.MOD_ID + ":backpack");
	}
}
