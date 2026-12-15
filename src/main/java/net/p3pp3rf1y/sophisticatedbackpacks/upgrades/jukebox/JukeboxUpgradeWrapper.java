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
 * Jukebox upgrade: plays a music disc placed in its slot through the vanilla record playback path (aux SFX
 * 1005). The "which disc is currently playing" state lives in the backpack's own NBT, so it travels with the
 * backpack whether carried or placed, and is never tied to a player.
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
			// keep playingDisc so the tick detects the removal and stops the music
			nbt.removeTag("disc");
		} else {
			NBTTagCompound tag = new NBTTagCompound();
			disc.writeToNBT(tag);
			nbt.setTag("disc", tag);
		}
	}

	@Override
	public void tick(EntityPlayer player, World world, double x, double y, double z) {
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

		if (!playingKey.isEmpty()) {
			world.playAuxSFXAtEntity(null, 1005, nbt.getInteger("playingX"), nbt.getInteger("playingY"),
					nbt.getInteger("playingZ"), 0);
		}

		if (!discKey.isEmpty() && disc.getItem() instanceof ItemRecord) {
			int ix = (int) x;
			int iy = (int) y;
			int iz = (int) z;
			world.playAuxSFXAtEntity(null, 1005, ix, iy, iz, Item.getIdFromItem(disc.getItem()));
			nbt.setInteger("playingX", ix);
			nbt.setInteger("playingY", iy);
			nbt.setInteger("playingZ", iz);
		}

		nbt.setString("playingDisc", discKey);
	}
}
