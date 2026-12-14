package net.p3pp3rf1y.sophisticatedbackpacks.network;

import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import cpw.mods.fml.relauncher.Side;
import net.p3pp3rf1y.sophisticatedbackpacks.SophisticatedBackpacks;

/**
 * Network channel. Messages are registered here; client-&gt;server messages use Side.SERVER.
 */
public final class PacketHandler {
	public static final SimpleNetworkWrapper CHANNEL = NetworkRegistry.INSTANCE.newSimpleChannel(SophisticatedBackpacks.MOD_ID);
	private static int id = 0;

	private PacketHandler() {}

	public static void init() {
		CHANNEL.registerMessage(OpenBackpackMessage.Handler.class, OpenBackpackMessage.class, nextId(), Side.SERVER);
		CHANNEL.registerMessage(SortBackpackMessage.Handler.class, SortBackpackMessage.class, nextId(), Side.SERVER);
		CHANNEL.registerMessage(UpgradeToggleMessage.Handler.class, UpgradeToggleMessage.class, nextId(), Side.SERVER);
		CHANNEL.registerMessage(InventoryInteractionMessage.Handler.class, InventoryInteractionMessage.class, nextId(), Side.SERVER);
		CHANNEL.registerMessage(FilterToggleMessage.Handler.class, FilterToggleMessage.class, nextId(), Side.SERVER);
		CHANNEL.registerMessage(RequestBackpackSyncMessage.Handler.class, RequestBackpackSyncMessage.class, nextId(), Side.SERVER);
		CHANNEL.registerMessage(ToggleTabMessage.Handler.class, ToggleTabMessage.class, nextId(), Side.SERVER);
	}

	public static int nextId() {
		return id++;
	}
}
