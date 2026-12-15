package net.p3pp3rf1y.sophisticatedbackpacks.upgrades.compacting;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.oredict.OreDictionary;
import net.p3pp3rf1y.sophisticatedbackpacks.api.ITickableUpgrade;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.upgrades.FilteredUpgradeWrapperBase;
import net.p3pp3rf1y.sophisticatedbackpacks.upgrades.UpgradeType;
import net.p3pp3rf1y.sophisticatedbackpacks.util.InventoryHelper;

/**
 * Compacts filtered items into their 2x2 (and 3x3 for the advanced variant) compressed form.
 */
public class CompactingUpgradeWrapper extends FilteredUpgradeWrapperBase implements ITickableUpgrade {
	private final boolean threeByThree;
	private int cooldown;

	public CompactingUpgradeWrapper(BackpackWrapper backpackWrapper, int upgradeSlot, UpgradeType type, int filterSlotCount, boolean threeByThree) {
		super(backpackWrapper, upgradeSlot, type, filterSlotCount);
		this.threeByThree = threeByThree;
	}

	@Override
	public void tick(EntityPlayer player, World world, double x, double y, double z) {
		if (cooldown > 0) {
			cooldown--;
			return;
		}
		cooldown = 20;

		BackpackWrapper wrapper = getBackpackWrapper();
		for (int i = 0; i < wrapper.getSizeInventory(); i++) {
			ItemStack stack = wrapper.getStackInSlot(i);
			if (stack == null) {
				continue;
			}
			CompactingHelper.CompactionRecipe recipe = CompactingHelper.getRecipe(stack);
			if (recipe == null || (!threeByThree && recipe.size > 4) || !getFilterLogic().matchesFilter(stack)) {
				continue;
			}
			int total = countItem(wrapper, recipe.input, recipe.inputMeta);
			if (total >= recipe.size) {
				int groups = total / recipe.size;
				removeItem(wrapper, recipe.input, recipe.inputMeta, groups * recipe.size);
				ItemStack output = recipe.output.copy();
				output.stackSize = groups;
				ItemStack leftover = InventoryHelper.insertIntoBackpack(wrapper, output);
				if (leftover != null) {
					player.entityDropItem(leftover, 0.0F);
				}
				return;
			}
		}
	}

	private int countItem(BackpackWrapper wrapper, Item item, int meta) {
		int count = 0;
		for (int i = 0; i < wrapper.getSizeInventory(); i++) {
			ItemStack stack = wrapper.getStackInSlot(i);
			if (stack != null && stack.getItem() == item && (meta == OreDictionary.WILDCARD_VALUE || stack.getItemDamage() == meta)) {
				count += stack.stackSize;
			}
		}
		return count;
	}

	private void removeItem(BackpackWrapper wrapper, Item item, int meta, int amount) {
		for (int i = 0; i < wrapper.getSizeInventory() && amount > 0; i++) {
			ItemStack stack = wrapper.getStackInSlot(i);
			if (stack != null && stack.getItem() == item && (meta == OreDictionary.WILDCARD_VALUE || stack.getItemDamage() == meta)) {
				int remove = Math.min(amount, stack.stackSize);
				stack.stackSize -= remove;
				amount -= remove;
				wrapper.setInventorySlotContents(i, stack.stackSize <= 0 ? null : stack);
			}
		}
	}
}
