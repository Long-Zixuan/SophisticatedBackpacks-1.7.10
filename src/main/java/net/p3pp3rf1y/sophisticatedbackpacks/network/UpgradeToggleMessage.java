package net.p3pp3rf1y.sophisticatedbackpacks.network;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayer;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.upgrades.UpgradeWrapperBase;
import net.p3pp3rf1y.sophisticatedbackpacks.util.InventoryHelper;

/** Client-&gt;server: toggles the enabled state of the upgrade in the given slot of worn backpacks. */
public class UpgradeToggleMessage implements IMessage {
	private int slot;

	public UpgradeToggleMessage() {
	}

	public UpgradeToggleMessage(int slot) {
		this.slot = slot;
	}

	@Override
	public void fromBytes(ByteBuf buf) {
		slot = buf.readInt();
	}

	@Override
	public void toBytes(ByteBuf buf) {
		buf.writeInt(slot);
	}

	public static class Handler implements IMessageHandler<UpgradeToggleMessage, IMessage> {
		@Override
		public IMessage onMessage(UpgradeToggleMessage message, MessageContext ctx) {
			final EntityPlayer player = ctx.getServerHandler().playerEntity;
			final UpgradeToggleMessage msg = message;
			net.p3pp3rf1y.sophisticatedbackpacks.util.MainThreadTasks.runLater(new Runnable() {
				@Override
				public void run() {
					for (BackpackWrapper wrapper : InventoryHelper.getWornBackpacks(player)) {
						UpgradeWrapperBase upgrade = wrapper.getUpgradeHandler().getWrapperForSlot(msg.slot);
						if (upgrade != null) {
							upgrade.toggleEnabled();
						}
					}
				}
			});
			return null;
		}
	}
}
