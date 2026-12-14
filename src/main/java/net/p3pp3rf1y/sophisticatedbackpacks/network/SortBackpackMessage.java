package net.p3pp3rf1y.sophisticatedbackpacks.network;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayer;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.util.InventoryHelper;

/** Client-&gt;server: sorts the worn backpacks. */
public class SortBackpackMessage implements IMessage {
	public SortBackpackMessage() {
	}

	@Override
	public void fromBytes(ByteBuf buf) {
	}

	@Override
	public void toBytes(ByteBuf buf) {
	}

	public static class Handler implements IMessageHandler<SortBackpackMessage, IMessage> {
		@Override
		public IMessage onMessage(SortBackpackMessage message, MessageContext ctx) {
			final EntityPlayer player = ctx.getServerHandler().playerEntity;
			net.p3pp3rf1y.sophisticatedbackpacks.util.MainThreadTasks.runLater(new Runnable() {
				@Override
				public void run() {
					for (BackpackWrapper wrapper : InventoryHelper.getWornBackpacks(player)) {
						wrapper.sort();
					}
				}
			});
			return null;
		}
	}
}
