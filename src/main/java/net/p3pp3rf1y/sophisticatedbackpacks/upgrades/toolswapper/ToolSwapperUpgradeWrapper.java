package net.p3pp3rf1y.sophisticatedbackpacks.upgrades.toolswapper;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemPickaxe;
import net.minecraft.item.ItemSpade;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.world.World;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.upgrades.UpgradeType;
import net.p3pp3rf1y.sophisticatedbackpacks.upgrades.UpgradeWrapperBase;
import net.p3pp3rf1y.sophisticatedbackpacks.util.InventoryHelper;

/**
 * Tool Swapper upgrade: on left-clicking a block or attacking an entity, swaps the correct tool /
 * weapon from the backpack into the player's hand.
 */
public class ToolSwapperUpgradeWrapper extends UpgradeWrapperBase {
	public ToolSwapperUpgradeWrapper(BackpackWrapper backpackWrapper, int upgradeSlot, UpgradeType type) {
		super(backpackWrapper, upgradeSlot, type);
	}

	public boolean trySwapForBlock(EntityPlayer player, World world, int x, int y, int z) {
		Block block = world.getBlock(x, y, z);
		String toolClass = block.getHarvestTool(world.getBlockMetadata(x, y, z));
		if (toolClass == null) {
			return false;
		}
		ItemStack held = player.getCurrentEquippedItem();
		if (held != null && matchesToolClass(held.getItem(), toolClass)) {
			return false;
		}
		int toolSlot = findToolSlot(toolClass);
		if (toolSlot < 0) {
			return false;
		}
		swapIntoHand(player, toolSlot);
		return true;
	}

	public boolean trySwapForEntity(EntityPlayer player) {
		ItemStack held = player.getCurrentEquippedItem();
		if (held != null && held.getItem() instanceof ItemSword) {
			return false;
		}
		int swordSlot = findSwordSlot();
		if (swordSlot < 0) {
			return false;
		}
		swapIntoHand(player, swordSlot);
		return true;
	}

	private int findToolSlot(String toolClass) {
		BackpackWrapper wrapper = getBackpackWrapper();
		for (int i = 0; i < wrapper.getSizeInventory(); i++) {
			ItemStack stack = wrapper.getStackInSlot(i);
			if (stack != null && matchesToolClass(stack.getItem(), toolClass)) {
				return i;
			}
		}
		return -1;
	}

	private int findSwordSlot() {
		BackpackWrapper wrapper = getBackpackWrapper();
		for (int i = 0; i < wrapper.getSizeInventory(); i++) {
			ItemStack stack = wrapper.getStackInSlot(i);
			if (stack != null && stack.getItem() instanceof ItemSword) {
				return i;
			}
		}
		return -1;
	}

	private void swapIntoHand(EntityPlayer player, int toolSlot) {
		BackpackWrapper wrapper = getBackpackWrapper();
		ItemStack tool = wrapper.decrStackSize(toolSlot, 1);
		ItemStack held = player.inventory.getStackInSlot(player.inventory.currentItem);
		player.inventory.setInventorySlotContents(player.inventory.currentItem, tool);
		if (held != null) {
			ItemStack leftover = InventoryHelper.insertIntoBackpack(wrapper, held);
			if (leftover != null) {
				player.entityDropItem(leftover, 0.0F);
			}
		}
	}

	private boolean matchesToolClass(Item item, String toolClass) {
		if ("pickaxe".equals(toolClass)) {
			return item instanceof ItemPickaxe;
		}
		if ("axe".equals(toolClass)) {
			return item instanceof ItemAxe;
		}
		if ("shovel".equals(toolClass)) {
			return item instanceof ItemSpade;
		}
		return false;
	}
}
