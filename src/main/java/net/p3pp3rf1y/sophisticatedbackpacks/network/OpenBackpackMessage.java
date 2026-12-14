package net.p3pp3rf1y.sophisticatedbackpacks.network;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.p3pp3rf1y.sophisticatedbackpacks.SophisticatedBackpacks;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackItem;
import net.p3pp3rf1y.sophisticatedbackpacks.common.gui.GuiHandler;

/** Client-&gt;server: opens the worn backpack's GUI. */
public class OpenBackpackMessage implements IMessage {
	public OpenBackpackMessage() {
	}

	@Override
	public void fromBytes(ByteBuf buf) {
	}

	@Override
	public void toBytes(ByteBuf buf) {
	}

	public static class Handler implements IMessageHandler<OpenBackpackMessage, IMessage> {
		@Override
		public IMessage onMessage(OpenBackpackMessage message, MessageContext ctx) {
			EntityPlayer player = ctx.getServerHandler().playerEntity;
			ItemStack backpack = player.getCurrentArmor(2);
			if (backpack != null && backpack.getItem() instanceof BackpackItem) {
				player.openGui(SophisticatedBackpacks.instance, GuiHandler.BACKPACK_GUI_ID, player.worldObj, -2, 2, 0);
			}
			return null;
		}
	}
}
