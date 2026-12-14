package net.p3pp3rf1y.sophisticatedbackpacks.network;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.p3pp3rf1y.sophisticatedbackpacks.common.gui.BackpackContainer;

/** Toggles the settings tab of an upgrade slot on the server when the tab in the GUI is clicked. */
public class ToggleTabMessage implements IMessage {
	private int upgradeSlot;

	public ToggleTabMessage() {
	}

	public ToggleTabMessage(int upgradeSlot) {
		this.upgradeSlot = upgradeSlot;
	}

	@Override
	public void fromBytes(ByteBuf buf) {
		upgradeSlot = buf.readInt();
	}

	@Override
	public void toBytes(ByteBuf buf) {
		buf.writeInt(upgradeSlot);
	}

	public static class Handler implements IMessageHandler<ToggleTabMessage, IMessage> {
		@Override
		public IMessage onMessage(ToggleTabMessage message, MessageContext ctx) {
			final EntityPlayerMP player = ctx.getServerHandler().playerEntity;
			final ToggleTabMessage msg = message;
			net.p3pp3rf1y.sophisticatedbackpacks.util.MainThreadTasks.runLater(new Runnable() {
				@Override
				public void run() {
					if (player.openContainer instanceof BackpackContainer) {
						((BackpackContainer) player.openContainer).toggleOpenTab(msg.upgradeSlot);
					}
				}
			});
			return null;
		}
	}
}
