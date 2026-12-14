package net.p3pp3rf1y.sophisticatedbackpacks.network;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.p3pp3rf1y.sophisticatedbackpacks.common.gui.BackpackContainer;

/**
 * Sent by the client right after the backpack screen opens, so the server pushes the current
 * container contents to the client. Without this the client can end up showing a stale backpack
 * (for example after closing and reopening the GUI).
 */
public class RequestBackpackSyncMessage implements IMessage {
	public RequestBackpackSyncMessage() {
	}

	@Override
	public void fromBytes(ByteBuf buf) {
	}

	@Override
	public void toBytes(ByteBuf buf) {
	}

	public static class Handler implements IMessageHandler<RequestBackpackSyncMessage, IMessage> {
		@Override
		public IMessage onMessage(RequestBackpackSyncMessage message, MessageContext ctx) {
			final EntityPlayerMP player = ctx.getServerHandler().playerEntity;
			net.p3pp3rf1y.sophisticatedbackpacks.util.MainThreadTasks.runLater(new Runnable() {
				@Override
				public void run() {
					Container container = player.openContainer;
					net.p3pp3rf1y.sophisticatedbackpacks.SophisticatedBackpacks.LOGGER.info("[SB-DEBUG] syncRequest container="
							+ container.getClass().getSimpleName() + " slots=" + container.inventorySlots.size());
					if (container instanceof BackpackContainer) {
						for (int i = 0; i < container.inventorySlots.size(); i++) {
							Slot slot = (Slot) container.inventorySlots.get(i);
							player.sendSlotContents(container, i, slot.getStack());
						}
					}
				}
			});
			return null;
		}
	}
}
