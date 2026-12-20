package net.p3pp3rf1y.sophisticatedbackpacks.client;

import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.util.MovingObjectPosition;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.client.MinecraftForgeClient;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackTileEntity;
import net.p3pp3rf1y.sophisticatedbackpacks.client.render.BackpackItemRenderer;
import net.p3pp3rf1y.sophisticatedbackpacks.client.render.BackpackLayer;
import net.p3pp3rf1y.sophisticatedbackpacks.client.render.BackpackTESR;
import net.p3pp3rf1y.sophisticatedbackpacks.init.ModItems;
import net.p3pp3rf1y.sophisticatedbackpacks.network.InventoryInteractionMessage;
import net.p3pp3rf1y.sophisticatedbackpacks.network.OpenBackpackMessage;
import net.p3pp3rf1y.sophisticatedbackpacks.network.PacketHandler;
import net.p3pp3rf1y.sophisticatedbackpacks.network.SortBackpackMessage;
import net.p3pp3rf1y.sophisticatedbackpacks.network.UpgradeToggleMessage;
import org.lwjgl.input.Keyboard;

/**
 * Client-side entry point: registers key bindings and dispatches them to the server.
 */
public final class ClientEventHandler {
	private static KeyBinding openBackpackKey;
	private static KeyBinding inventoryInteractionKey;
	private static KeyBinding sortKey;
	private static final KeyBinding[] toggleUpgradeKeys = new KeyBinding[5];

	private ClientEventHandler() {
	}

	public static void init() {
		String category = "keybind.sophisticatedbackpacks.category";
		openBackpackKey = new KeyBinding("keybind.sophisticatedbackpacks.open_backpack", Keyboard.KEY_B, category);
		inventoryInteractionKey = new KeyBinding("keybind.sophisticatedbackpacks.inventory_interaction", Keyboard.KEY_C, category);
		sortKey = new KeyBinding("keybind.sophisticatedbackpacks.sort", Keyboard.KEY_R, category);
		ClientRegistry.registerKeyBinding(openBackpackKey);
		ClientRegistry.registerKeyBinding(inventoryInteractionKey);
		ClientRegistry.registerKeyBinding(sortKey);
		for (int i = 0; i < 5; i++) {
			toggleUpgradeKeys[i] = new KeyBinding("keybind.sophisticatedbackpacks.toggle_upgrade_" + (i + 1), Keyboard.KEY_NUMPAD1 + i, category);
			ClientRegistry.registerKeyBinding(toggleUpgradeKeys[i]);
		}
		FMLCommonHandler.instance().bus().register(new TickHandler());
		MinecraftForge.EVENT_BUS.register(new BackpackLayer());
		ClientRegistry.bindTileEntitySpecialRenderer(BackpackTileEntity.class, new BackpackTESR());
		BackpackItemRenderer backpackItemRenderer = new BackpackItemRenderer();
		MinecraftForgeClient.registerItemRenderer(ModItems.BACKPACK, backpackItemRenderer);
		MinecraftForgeClient.registerItemRenderer(ModItems.COPPER_BACKPACK, backpackItemRenderer);
		MinecraftForgeClient.registerItemRenderer(ModItems.IRON_BACKPACK, backpackItemRenderer);
		MinecraftForgeClient.registerItemRenderer(ModItems.GOLD_BACKPACK, backpackItemRenderer);
		MinecraftForgeClient.registerItemRenderer(ModItems.DIAMOND_BACKPACK, backpackItemRenderer);
		MinecraftForgeClient.registerItemRenderer(ModItems.NETHERITE_BACKPACK, backpackItemRenderer);
	}

	public static class TickHandler {
		@SubscribeEvent
		public void onClientTick(TickEvent.ClientTickEvent event) {
			if (event.phase != TickEvent.Phase.END) {
				return;
			}
			Minecraft mc = Minecraft.getMinecraft();
			if (mc.thePlayer == null || mc.theWorld == null) {
				return;
			}
			if (openBackpackKey.isPressed()) {
				PacketHandler.CHANNEL.sendToServer(new OpenBackpackMessage());
			}
			if (sortKey.isPressed()) {
				PacketHandler.CHANNEL.sendToServer(new SortBackpackMessage());
			}
			if (inventoryInteractionKey.isPressed()) {
				MovingObjectPosition mop = mc.objectMouseOver;
				if (mop != null && mop.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK) {
					PacketHandler.CHANNEL.sendToServer(new InventoryInteractionMessage(mop.blockX, mop.blockY, mop.blockZ));
				}
			}
			for (int i = 0; i < 5; i++) {
				if (toggleUpgradeKeys[i].isPressed()) {
					PacketHandler.CHANNEL.sendToServer(new UpgradeToggleMessage(i));
				}
			}
		}
	}
}
