package net.p3pp3rf1y.sophisticatedbackpacks.common;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraftforge.common.ChestGenHooks;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.LivingSpawnEvent;
import net.p3pp3rf1y.sophisticatedbackpacks.Config;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackItem;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.init.ModItems;

import java.util.Random;

/**
 * Occasionally equips a backpack on a spawned mob (optionally with loot and buffs) and makes it drop
 * on death.
 */
public class EntityBackpackAdditionHandler {
	@SubscribeEvent
	public void onCheckSpawn(LivingSpawnEvent.CheckSpawn event) {
		if (event.world.isRemote || !(event.entityLiving instanceof EntityLiving)) {
			return;
		}
		EntityLiving entity = (EntityLiving) event.entityLiving;
		if (entity.worldObj.rand.nextDouble() >= Config.COMMON.entityBackpackAdditions.chance) {
			return;
		}
		int tier = entity.worldObj.rand.nextInt(3);
		ItemStack backpack = createBackpack(tier);
		if (Config.COMMON.entityBackpackAdditions.addLoot) {
			fillWithLoot(backpack, entity.worldObj.rand);
		}
		entity.setCurrentItemOrArmor(3, backpack); // chest slot
		applyBuffs(entity, tier);
	}

	@SubscribeEvent
	public void onLivingDrops(LivingDropsEvent event) {
		if (event.entityLiving.worldObj.isRemote || !(event.entityLiving instanceof EntityLiving)) {
			return;
		}
		EntityLiving entity = (EntityLiving) event.entityLiving;
		ItemStack backpack = entity.getEquipmentInSlot(3);
		if (backpack == null || !(backpack.getItem() instanceof BackpackItem)) {
			return;
		}
		double chance = Config.COMMON.entityBackpackAdditions.backpackDropChance
				+ event.lootingLevel * Config.COMMON.entityBackpackAdditions.lootingChanceIncreasePerLevel;
		if (entity.worldObj.rand.nextDouble() >= chance) {
			return;
		}
		entity.setCurrentItemOrArmor(3, null);
		event.drops.add(new EntityItem(entity.worldObj, entity.posX, entity.posY, entity.posZ, backpack));
	}

	private ItemStack createBackpack(int tier) {
		switch (tier) {
			case 0:
				return new ItemStack(ModItems.BACKPACK);
			case 1:
				return new ItemStack(ModItems.IRON_BACKPACK);
			default:
				return new ItemStack(ModItems.GOLD_BACKPACK);
		}
	}

	private void applyBuffs(EntityLiving entity, int tier) {
		if (Config.COMMON.entityBackpackAdditions.buffHealth && tier > 0) {
			entity.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(entity.getMaxHealth() + tier * 4.0D);
			entity.setHealth(entity.getMaxHealth());
		}
		if (Config.COMMON.entityBackpackAdditions.equipWithArmor && tier >= 1) {
			boolean gold = tier >= 2;
			entity.setCurrentItemOrArmor(1, new ItemStack(gold ? Items.golden_boots : Items.iron_boots));
			entity.setCurrentItemOrArmor(2, new ItemStack(gold ? Items.golden_leggings : Items.iron_leggings));
			entity.setCurrentItemOrArmor(4, new ItemStack(gold ? Items.golden_helmet : Items.iron_helmet));
		}
		if (Config.COMMON.entityBackpackAdditions.buffWithPotionEffects && tier >= 1) {
			entity.addPotionEffect(new PotionEffect(Potion.damageBoost.id, 6000, tier - 1));
		}
	}

	private void fillWithLoot(ItemStack backpack, Random rand) {
		BackpackWrapper wrapper = new BackpackWrapper(backpack);
		WeightedRandomChestContent[] items = ChestGenHooks.getInfo(ChestGenHooks.DUNGEON_CHEST).getItems(rand);
		int count = Math.min(5, wrapper.getSizeInventory());
		for (int i = 0; i < count && items.length > 0; i++) {
			WeightedRandomChestContent content = items[rand.nextInt(items.length)];
			if (content != null && content.theItemId != null) {
				wrapper.setInventorySlotContents(i, content.theItemId.copy());
			}
		}
	}
}
