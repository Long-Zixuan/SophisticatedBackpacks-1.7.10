package net.p3pp3rf1y.sophisticatedbackpacks.common;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.registry.EntityRegistry;
import net.minecraftforge.common.MinecraftForge;
import net.p3pp3rf1y.sophisticatedbackpacks.SophisticatedBackpacks;
import net.p3pp3rf1y.sophisticatedbackpacks.common.gui.GuiHandler;
import net.p3pp3rf1y.sophisticatedbackpacks.network.PacketHandler;
import net.p3pp3rf1y.sophisticatedbackpacks.upgrades.everlasting.EverlastingBackpackItemEntity;

public class CommonProxy {
	public void preInit(FMLPreInitializationEvent event) {
		EntityRegistry.registerModEntity(EverlastingBackpackItemEntity.class, "everlasting_backpack_item", 0,
				SophisticatedBackpacks.instance, 64, 1, true);
	}

	public void init(FMLInitializationEvent event) {
		PacketHandler.init();
		NetworkRegistry.INSTANCE.registerGuiHandler(SophisticatedBackpacks.instance, new GuiHandler());
		registerEventHandlers();
	}

	public void postInit(FMLPostInitializationEvent event) {
	}

	protected void registerEventHandlers() {
		// Common (server + client) event handlers are registered here.
		MinecraftForge.EVENT_BUS.register(new EventHandler());
		MinecraftForge.EVENT_BUS.register(new EntityBackpackAdditionHandler());
		FMLCommonHandler.instance().bus().register(new ServerTickHandler());
	}

	/** Client-only: returns the running client player entity (null on server). */
	public net.minecraft.entity.player.EntityPlayer getClientPlayer() {
		return null;
	}

	public boolean isClient() {
		return FMLCommonHandler.instance().getEffectiveSide().isClient();
	}

	/** Client-only: builds the client-side GUI element. Returns null on the server. */
	public Object getClientGuiElement(int id, net.minecraft.entity.player.EntityPlayer player, net.minecraft.world.World world, int x, int y, int z) {
		return null;
	}
}
