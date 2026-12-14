package net.p3pp3rf1y.sophisticatedbackpacks;

import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.SidedProxy;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import net.minecraft.creativetab.CreativeTabs;
import net.p3pp3rf1y.sophisticatedbackpacks.common.CommonProxy;
import net.p3pp3rf1y.sophisticatedbackpacks.init.ModBlocks;
import net.p3pp3rf1y.sophisticatedbackpacks.init.ModCompat;
import net.p3pp3rf1y.sophisticatedbackpacks.init.ModFluids;
import net.p3pp3rf1y.sophisticatedbackpacks.init.ModItems;
import net.p3pp3rf1y.sophisticatedbackpacks.init.ModRecipes;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(modid = SophisticatedBackpacks.MOD_ID, name = SophisticatedBackpacks.NAME, version = SophisticatedBackpacks.VERSION,
		dependencies = "after:etfuturum")
public class SophisticatedBackpacks {
	public static final String MOD_ID = "sophisticatedbackpacks";
	public static final String NAME = "Sophisticated Backpacks";
	public static final String VERSION = "1.7.10-1.0.0";
	public static final Logger LOGGER = LogManager.getLogger(MOD_ID);

	@Mod.Instance(MOD_ID)
	public static SophisticatedBackpacks instance;

	@SidedProxy(clientSide = "net.p3pp3rf1y.sophisticatedbackpacks.client.ClientProxy",
			serverSide = "net.p3pp3rf1y.sophisticatedbackpacks.common.CommonProxy")
	public static CommonProxy proxy;

	public static CreativeTabs tab = new SBItemGroup();

	@Mod.EventHandler
	public void preInit(FMLPreInitializationEvent event) {
		Config.init(event.getSuggestedConfigurationFile());
		ModFluids.init();
		ModBlocks.registerBlocks();
		ModItems.registerItems();
		ModCompat.preInit();
		proxy.preInit(event);
	}

	@Mod.EventHandler
	public void init(FMLInitializationEvent event) {
		ModRecipes.init();
		ModCompat.init();
		proxy.init(event);
	}

	@Mod.EventHandler
	public void postInit(FMLPostInitializationEvent event) {
		proxy.postInit(event);
	}
}
