package net.p3pp3rf1y.sophisticatedbackpacks.network;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayer;
import net.p3pp3rf1y.sophisticatedbackpacks.util.InventoryInteractionHelper;

/** Client-&gt;server: triggers inventory interaction (restock/deposit) on the given block. */
public class InventoryInteractionMessage implements IMessage {
	private int x;
	private int y;
	private int z;

	public InventoryInteractionMessage() {
	}

	public InventoryInteractionMessage(int x, int y, int z) {
		this.x = x;
		this.y = y;
		this.z = z;
	}

	@Override
	public void fromBytes(ByteBuf buf) {
		x = buf.readInt();
		y = buf.readInt();
		z = buf.readInt();
	}

	@Override
	public void toBytes(ByteBuf buf) {
		buf.writeInt(x);
		buf.writeInt(y);
		buf.writeInt(z);
	}

	public static class Handler implements IMessageHandler<InventoryInteractionMessage, IMessage> {
		@Override
		public IMessage onMessage(InventoryInteractionMessage message, MessageContext ctx) {
			EntityPlayer player = ctx.getServerHandler().playerEntity;
			InventoryInteractionHelper.tryInventoryInteraction(player, player.worldObj, message.x, message.y, message.z);
			return null;
		}
	}
}
