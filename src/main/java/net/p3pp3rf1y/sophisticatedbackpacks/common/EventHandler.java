package net.p3pp3rf1y.sophisticatedbackpacks.common;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraftforge.event.entity.living.LivingEvent.LivingUpdateEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.EntityItemPickupEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.p3pp3rf1y.sophisticatedbackpacks.Config;
import net.p3pp3rf1y.sophisticatedbackpacks.api.IPickupResponseUpgrade;
import net.p3pp3rf1y.sophisticatedbackpacks.api.IVoidUpgrade;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackItem;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.upgrades.UpgradeWrapperBase;
import net.p3pp3rf1y.sophisticatedbackpacks.upgrades.toolswapper.ToolSwapperUpgradeWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.util.InventoryHelper;

/**
 * Common (server + client) event handlers. Item pickup is routed through worn backpacks: void
 * upgrades consume matching items first, then pickup upgrades store them.
 */
public class EventHandler {
	private int slownessCheckCooldown;

	@SubscribeEvent
	public void onLivingUpdate(LivingUpdateEvent event) {
		if (!Config.COMMON.nerfsConfig.tooManyBackpacksSlowness || !(event.entityLiving instanceof EntityPlayer)) {
			return;
		}
		EntityPlayer player = (EntityPlayer) event.entityLiving;
		if (player.worldObj.isRemote) {
			return;
		}
		if (slownessCheckCooldown > 0) {
			slownessCheckCooldown--;
			return;
		}
		slownessCheckCooldown = 20;
		int extra = countBackpacks(player) - Config.COMMON.nerfsConfig.maxNumberOfBackpacks;
		if (extra > 0) {
			int level = (int) Math.ceil(extra * Config.COMMON.nerfsConfig.slownessLevelsPerAdditionalBackpack);
			player.addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 40, Math.max(0, level - 1)));
		}
	}

	private int countBackpacks(EntityPlayer player) {
		int count = 0;
		for (ItemStack stack : player.inventory.mainInventory) {
			if (stack != null && stack.getItem() instanceof BackpackItem) {
				count++;
			}
		}
		for (ItemStack stack : player.inventory.armorInventory) {
			if (stack != null && stack.getItem() instanceof BackpackItem) {
				count++;
			}
		}
		return count;
	}
	@SubscribeEvent
	public void onItemPickup(EntityItemPickupEvent event) {
		if (event.isCanceled() || event.item.isDead) {
			return;
		}
		ItemStack stack = event.item.getEntityItem();
		if (stack == null) {
			return;
		}

		for (BackpackWrapper wrapper : InventoryHelper.getWornBackpacks(event.entityPlayer)) {
			for (UpgradeWrapperBase upgrade : wrapper.getUpgradeHandler().getWrappersThatImplement(IVoidUpgrade.class)) {
				if (upgrade.isEnabled() && ((IVoidUpgrade) upgrade).shouldVoidItem(stack)) {
					event.item.setDead();
					event.setCanceled(true);
					return;
				}
			}
		}

		for (BackpackWrapper wrapper : InventoryHelper.getWornBackpacks(event.entityPlayer)) {
			for (UpgradeWrapperBase upgrade : wrapper.getUpgradeHandler().getWrappersThatImplement(IPickupResponseUpgrade.class)) {
				if (!upgrade.isEnabled() || !((IPickupResponseUpgrade) upgrade).shouldPickupItem(stack)) {
					continue;
				}
				ItemStack leftover = InventoryHelper.insertIntoBackpack(wrapper, stack);
				if (leftover == null) {
					event.item.setDead();
					event.setCanceled(true);
					return;
				}
				stack = leftover;
				event.item.setEntityItemStack(stack);
			}
		}
	}

	@SubscribeEvent
	public void onBlockLeftClick(PlayerInteractEvent event) {
		if (event.action != PlayerInteractEvent.Action.LEFT_CLICK_BLOCK) {
			return;
		}
		for (BackpackWrapper wrapper : InventoryHelper.getWornBackpacks(event.entityPlayer)) {
			for (UpgradeWrapperBase upgrade : wrapper.getUpgradeHandler().getWrappersThatImplement(ToolSwapperUpgradeWrapper.class)) {
				if (upgrade.isEnabled() && ((ToolSwapperUpgradeWrapper) upgrade).trySwapForBlock(event.entityPlayer, event.world, event.x, event.y, event.z)) {
					return;
				}
			}
		}
	}

	@SubscribeEvent
	public void onCauldronInteract(PlayerInteractEvent event) {
		if (event.action != PlayerInteractEvent.Action.RIGHT_CLICK_BLOCK || event.entityPlayer.worldObj.isRemote) {
			return;
		}
		Block block = event.world.getBlock(event.x, event.y, event.z);
		if (block != Blocks.cauldron) {
			return;
		}
		ItemStack held = event.entityPlayer.getCurrentEquippedItem();
		if (held == null || !(held.getItem() instanceof BackpackItem)) {
			return;
		}
		BackpackWrapper wrapper = new BackpackWrapper(held);
		if (wrapper.getClothColor() == BackpackWrapper.DEFAULT_CLOTH_COLOR
				&& wrapper.getBorderColor() == BackpackWrapper.DEFAULT_BORDER_COLOR) {
			return;
		}
		int meta = event.world.getBlockMetadata(event.x, event.y, event.z);
		if (meta <= 0) {
			return;
		}
		wrapper.setColors(BackpackWrapper.DEFAULT_CLOTH_COLOR, BackpackWrapper.DEFAULT_BORDER_COLOR);
		event.world.setBlockMetadataWithNotify(event.x, event.y, event.z, meta - 1, 3);
	}

	@SubscribeEvent
	public void onAttackEntity(AttackEntityEvent event) {
		for (BackpackWrapper wrapper : InventoryHelper.getWornBackpacks(event.entityPlayer)) {
			for (UpgradeWrapperBase upgrade : wrapper.getUpgradeHandler().getWrappersThatImplement(ToolSwapperUpgradeWrapper.class)) {
				if (upgrade.isEnabled() && ((ToolSwapperUpgradeWrapper) upgrade).trySwapForEntity(event.entityPlayer)) {
					return;
				}
			}
		}
	}
}
