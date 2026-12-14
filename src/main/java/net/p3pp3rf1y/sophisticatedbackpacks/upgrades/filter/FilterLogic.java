package net.p3pp3rf1y.sophisticatedbackpacks.upgrades.filter;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.p3pp3rf1y.sophisticatedbackpacks.Config;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.upgrades.UpgradeType;

/**
 * Per-upgrade item filter. Filter stacks are stored in the upgrade slot's settings NBT. Uses
 * allow-list semantics: an empty filter matches everything.
 */
public class FilterLogic {
	public static final String FILTER_TAG = "filter";

	/** Filter slot count for a given upgrade type (0 when the type has no filter). */
	public static int getFilterSlotCount(UpgradeType type) {
		switch (type) {
			case PICKUP:
				return Config.COMMON.pickupUpgrade.filterSlots;
			case ADVANCED_PICKUP:
				return Config.COMMON.advancedPickupUpgrade.filterSlots;
			case FILTER:
				return Config.COMMON.filterUpgrade.filterSlots;
			case ADVANCED_FILTER:
				return Config.COMMON.advancedFilterUpgrade.filterSlots;
			case MAGNET:
				return Config.COMMON.magnetUpgrade.filterSlots;
			case ADVANCED_MAGNET:
				return Config.COMMON.advancedMagnetUpgrade.filterSlots;
			case FEEDING:
				return Config.COMMON.feedingUpgrade.filterSlots;
			case ADVANCED_FEEDING:
				return Config.COMMON.advancedFeedingUpgrade.filterSlots;
			case VOID:
				return Config.COMMON.voidUpgrade.filterSlots;
			case ADVANCED_VOID:
				return Config.COMMON.advancedVoidUpgrade.filterSlots;
			case REFILL:
				return Config.COMMON.refillUpgrade.filterSlots;
			case COMPACTING:
				return Config.COMMON.compactingUpgrade.filterSlots;
			case ADVANCED_COMPACTING:
				return Config.COMMON.advancedCompactingUpgrade.filterSlots;
			case RESTOCK:
				return Config.COMMON.restockUpgrade.filterSlots;
			case ADVANCED_RESTOCK:
				return Config.COMMON.advancedRestockUpgrade.filterSlots;
			case DEPOSIT:
				return Config.COMMON.depositUpgrade.filterSlots;
			case ADVANCED_DEPOSIT:
				return Config.COMMON.advancedDepositUpgrade.filterSlots;
			default:
				return 0;
		}
	}

	/** Filter slots displayed per row for a given upgrade type (3 default). */
	public static int getFilterSlotsInRow(UpgradeType type) {
		switch (type) {
			case PICKUP:
				return Config.COMMON.pickupUpgrade.slotsInRow;
			case ADVANCED_PICKUP:
				return Config.COMMON.advancedPickupUpgrade.slotsInRow;
			case FILTER:
				return Config.COMMON.filterUpgrade.slotsInRow;
			case ADVANCED_FILTER:
				return Config.COMMON.advancedFilterUpgrade.slotsInRow;
			case MAGNET:
				return Config.COMMON.magnetUpgrade.slotsInRow;
			case ADVANCED_MAGNET:
				return Config.COMMON.advancedMagnetUpgrade.slotsInRow;
			case FEEDING:
				return Config.COMMON.feedingUpgrade.slotsInRow;
			case ADVANCED_FEEDING:
				return Config.COMMON.advancedFeedingUpgrade.slotsInRow;
			case VOID:
				return Config.COMMON.voidUpgrade.slotsInRow;
			case ADVANCED_VOID:
				return Config.COMMON.advancedVoidUpgrade.slotsInRow;
			case REFILL:
				return Config.COMMON.refillUpgrade.slotsInRow;
			case COMPACTING:
				return Config.COMMON.compactingUpgrade.slotsInRow;
			case ADVANCED_COMPACTING:
				return Config.COMMON.advancedCompactingUpgrade.slotsInRow;
			case RESTOCK:
				return Config.COMMON.restockUpgrade.slotsInRow;
			case ADVANCED_RESTOCK:
				return Config.COMMON.advancedRestockUpgrade.slotsInRow;
			case DEPOSIT:
				return Config.COMMON.depositUpgrade.slotsInRow;
			case ADVANCED_DEPOSIT:
				return Config.COMMON.advancedDepositUpgrade.slotsInRow;
			default:
				return 3;
		}
	}

	private final BackpackWrapper wrapper;
	private final int upgradeSlot;
	private final int filterSlotCount;

	public FilterLogic(BackpackWrapper wrapper, int upgradeSlot, int filterSlotCount) {
		this.wrapper = wrapper;
		this.upgradeSlot = upgradeSlot;
		this.filterSlotCount = filterSlotCount;
	}

	public int getFilterSlotCount() {
		return filterSlotCount;
	}

	private NBTTagCompound getNbt() {
		return wrapper.getUpgradeSettingsForSlot(upgradeSlot);
	}

	private NBTTagList getFilterList() {
		NBTTagCompound nbt = getNbt();
		NBTTagList list = nbt.getTagList(FILTER_TAG, 10);
		if (list.tagCount() != filterSlotCount) {
			list = new NBTTagList();
			for (int i = 0; i < filterSlotCount; i++) {
				list.appendTag(new NBTTagCompound());
			}
			nbt.setTag(FILTER_TAG, list);
		}
		return list;
	}

	public ItemStack getFilterStack(int index) {
		if (index < 0 || index >= filterSlotCount) {
			return null;
		}
		NBTTagCompound tag = getFilterList().getCompoundTagAt(index);
		if (tag.hasNoTags()) {
			return null;
		}
		return ItemStack.loadItemStackFromNBT(tag);
	}

	public void setFilterStack(int index, ItemStack stack) {
		if (index < 0 || index >= filterSlotCount) {
			return;
		}
		NBTTagList list = getFilterList();
		NBTTagCompound tag = new NBTTagCompound();
		if (stack != null) {
			stack.writeToNBT(tag);
		}
		list.func_150304_a(index, tag);
	}

	public boolean matchesFilter(ItemStack stack) {
		if (stack == null) {
			return false;
		}
		boolean hasAnyFilter = false;
		for (int i = 0; i < filterSlotCount; i++) {
			ItemStack filter = getFilterStack(i);
			if (filter == null) {
				continue;
			}
			hasAnyFilter = true;
			if (matchesStack(filter, stack)) {
				return true;
			}
		}
		return !hasAnyFilter;
	}

	private boolean matchesStack(ItemStack filter, ItemStack stack) {
		if (filter.getItem() != stack.getItem()) {
			return false;
		}
		if (isMatchDurability() && filter.getItemDamage() != stack.getItemDamage()) {
			return false;
		}
		return !isMatchNbt() || ItemStack.areItemStackTagsEqual(filter, stack);
	}

	public boolean isMatchDurability() {
		return getNbt().getBoolean("matchDurability");
	}

	public void setMatchDurability(boolean matchDurability) {
		getNbt().setBoolean("matchDurability", matchDurability);
	}

	public boolean isMatchNbt() {
		return getNbt().getBoolean("matchNbt");
	}

	public void setMatchNbt(boolean matchNbt) {
		getNbt().setBoolean("matchNbt", matchNbt);
	}
}
