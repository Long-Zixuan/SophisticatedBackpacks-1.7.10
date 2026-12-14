package net.p3pp3rf1y.sophisticatedbackpacks.network;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayer;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.upgrades.FilteredUpgradeWrapperBase;
import net.p3pp3rf1y.sophisticatedbackpacks.upgrades.UpgradeWrapperBase;
import net.p3pp3rf1y.sophisticatedbackpacks.util.InventoryHelper;

/** Client-&gt;server: toggles a filter match flag (0 = durability, 1 = NBT) on the given upgrade slot. */
public class FilterToggleMessage implements IMessage {
	private int slot;
	private int flag;

	public FilterToggleMessage() {
	}

	public FilterToggleMessage(int slot, int flag) {
		this.slot = slot;
		this.flag = flag;
	}

	@Override
	public void fromBytes(ByteBuf buf) {
		slot = buf.readInt();
		flag = buf.readInt();
	}

	@Override
	public void toBytes(ByteBuf buf) {
		buf.writeInt(slot);
		buf.writeInt(flag);
	}

	public static class Handler implements IMessageHandler<FilterToggleMessage, IMessage> {
		@Override
		public IMessage onMessage(FilterToggleMessage message, MessageContext ctx) {
			final EntityPlayer player = ctx.getServerHandler().playerEntity;
			final FilterToggleMessage msg = message;
			net.p3pp3rf1y.sophisticatedbackpacks.util.MainThreadTasks.runLater(new Runnable() {
				@Override
				public void run() {
					for (BackpackWrapper wrapper : InventoryHelper.getWornBackpacks(player)) {
						UpgradeWrapperBase upgrade = wrapper.getUpgradeHandler().getWrapperForSlot(msg.slot);
						if (upgrade instanceof FilteredUpgradeWrapperBase) {
							FilteredUpgradeWrapperBase filtered = (FilteredUpgradeWrapperBase) upgrade;
							if (msg.flag == 0) {
								filtered.getFilterLogic().setMatchDurability(!filtered.getFilterLogic().isMatchDurability());
							} else {
								filtered.getFilterLogic().setMatchNbt(!filtered.getFilterLogic().isMatchNbt());
							}
						}
					}
				}
			});
			return null;
		}
	}
}
