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

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Jukebox upgrade: plays a music disc placed in its slot through the vanilla record playback path
 * (aux SFX 1005). The transient "what is currently playing" state is kept in a server-side map keyed
 * by player + upgrade slot, NOT in the backpack NBT, so the container's detached working copy can never
 * clobber it.
 */
public class JukeboxUpgradeWrapper extends UpgradeWrapperBase implements ITickableUpgrade {
	private static final Map<String, String> PLAYING_DISC = new ConcurrentHashMap<String, String>();
	private static final Map<String, int[]> PLAYING_POS = new ConcurrentHashMap<String, int[]>();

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

	private String mapKey(EntityPlayer player) {
		return player.getGameProfile().getId().toString() + ":" + getUpgradeSlot();
	}

	@Override
	public void tick(EntityPlayer player, World world) {
		if (world.isRemote) {
			return;
		}
		String key = mapKey(player);
		ItemStack disc = getDisc();
		String discKey = disc == null ? "" : Item.getIdFromItem(disc.getItem()) + ":" + disc.getItemDamage();
		String current = PLAYING_DISC.containsKey(key) ? PLAYING_DISC.get(key) : "";

		if (discKey.equals(current)) {
			return; // already playing this disc
		}

		int[] oldPos = PLAYING_POS.get(key);
		if (!current.isEmpty() && oldPos != null) {
			world.playAuxSFXAtEntity(null, 1005, oldPos[0], oldPos[1], oldPos[2], 0);
		}

		if (!discKey.isEmpty() && disc.getItem() instanceof ItemRecord) {
			int x = (int) player.posX;
			int y = (int) player.posY;
			int z = (int) player.posZ;
			world.playAuxSFXAtEntity(null, 1005, x, y, z, Item.getIdFromItem(disc.getItem()));
			PLAYING_POS.put(key, new int[]{x, y, z});
		} else {
			PLAYING_POS.remove(key);
		}

		PLAYING_DISC.put(key, discKey);
	}
}
