package net.p3pp3rf1y.sophisticatedbackpacks.upgrades.jukebox;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemRecord;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.p3pp3rf1y.sophisticatedbackpacks.api.ITickableUpgrade;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.upgrades.UpgradeType;
import net.p3pp3rf1y.sophisticatedbackpacks.upgrades.UpgradeWrapperBase;

/**
 * Jukebox upgrade: plays a music disc placed in its slot through the vanilla record playback path
 * (aux SFX 1005), which also shows "Now Playing" and stops the previous record when the disc changes.
 */
public class JukeboxUpgradeWrapper extends UpgradeWrapperBase implements ITickableUpgrade {
	public JukeboxUpgradeWrapper(BackpackWrapper backpackWrapper, int upgradeSlot, UpgradeType type) {
		super(backpackWrapper, upgradeSlot, type);
	}

	public ItemStack getDisc() {
		NBTTagCompound nbt = getNbt();
		if (!nbt.hasKey("disc")) {
			return null;
		}
		return ItemStack.loadItemStackFromNBT(nbt.getCompoundTag("disc"));
	}

	public void setDisc(ItemStack disc) {
		NBTTagCompound nbt = getNbt();
		if (disc == null) {
			nbt.removeTag("disc");
		} else {
			NBTTagCompound tag = new NBTTagCompound();
			disc.writeToNBT(tag);
			nbt.setTag("disc", tag);
		}
	}

	@Override
	public void tick(EntityPlayer player, World world) {
		if (world.isRemote) {
			return;
		}
		NBTTagCompound nbt = getNbt();
		ItemStack disc = getDisc();
		String discKey = disc == null ? "" : Item.getIdFromItem(disc.getItem()) + ":" + disc.getItemDamage();
		String playingKey = nbt.getString("playingDisc");

		if (discKey.equals(playingKey)) {
			return; // already playing this disc
		}

		// stop the previous record at the position where it was started
		if (!playingKey.isEmpty()) {
			world.playAuxSFXAtEntity(null, 1005, nbt.getInteger("playingX"), nbt.getInteger("playingY"),
					nbt.getInteger("playingZ"), 0);
		}

		if (!discKey.isEmpty() && disc.getItem() instanceof ItemRecord) {
			int x = (int) player.posX;
			int y = (int) player.posY;
			int z = (int) player.posZ;
			world.playAuxSFXAtEntity(null, 1005, x, y, z, Item.getIdFromItem(disc.getItem()));
			nbt.setInteger("playingX", x);
			nbt.setInteger("playingY", y);
			nbt.setInteger("playingZ", z);
		}

		nbt.setString("playingDisc", discKey);
	}
}
