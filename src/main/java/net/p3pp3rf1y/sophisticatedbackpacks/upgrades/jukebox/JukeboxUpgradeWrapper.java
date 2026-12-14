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
 * Jukebox upgrade: plays a music disc placed in its slot as a record at the player's position.
 */
public class JukeboxUpgradeWrapper extends UpgradeWrapperBase implements ITickableUpgrade {
	private int cooldown;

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
			nbt.setBoolean("playing", false);
		} else {
			NBTTagCompound tag = new NBTTagCompound();
			disc.writeToNBT(tag);
			nbt.setTag("disc", tag);
		}
	}

	@Override
	public void tick(EntityPlayer player, World world) {
		if (cooldown > 0) {
			cooldown--;
			return;
		}
		cooldown = 20;

		ItemStack disc = getDisc();
		NBTTagCompound nbt = getNbt();
		if (disc != null && disc.getItem() instanceof ItemRecord && !nbt.getBoolean("playing")) {
			world.playAuxSFXAtEntity(null, 1005, (int) player.posX, (int) player.posY, (int) player.posZ,
					Item.getIdFromItem(disc.getItem()));
			nbt.setBoolean("playing", true);
		}
	}
}
