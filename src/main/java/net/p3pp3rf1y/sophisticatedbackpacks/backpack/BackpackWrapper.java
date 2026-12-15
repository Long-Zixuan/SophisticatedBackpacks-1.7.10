package net.p3pp3rf1y.sophisticatedbackpacks.backpack;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

/**
 * NBT-backed backpack data model. In the 1.16.x mod this data lived in a capability wrapper plus a
 * UUID-keyed world storage; for 1.7.10 the inventory, upgrades and settings are stored directly on
 * the backpack ItemStack's tag compound, which keeps contents bound to the item.
 */
public class BackpackWrapper implements IInventory {
	public static final String INVENTORY_TAG = "inventory";
	public static final String UPGRADE_INVENTORY_TAG = "upgradeInventory";
	public static final String UPGRADE_SETTINGS_TAG = "upgradeSettings";
	public static final String SETTINGS_TAG = "settings";
	public static final String CONTENTS_UUID_TAG = "contentsUuid";
	public static final String CLOTH_COLOR_TAG = "clothColor";
	public static final String BORDER_COLOR_TAG = "borderColor";
	public static final String OPEN_TAB_ID_TAG = "openTabId";
	public static final String SORT_BY_TAG = "sortBy";
	public static final String LOOT_TABLE_NAME_TAG = "lootTableName";
	public static final String LOOT_PERCENTAGE_TAG = "lootPercentage";

	public static final int DEFAULT_CLOTH_COLOR = 13394234;
	public static final int DEFAULT_BORDER_COLOR = 6434330;

	private ItemStack backpack;
	private final BackpackItem backpackItem;
	private net.minecraft.entity.player.EntityPlayer contextPlayer;
	private net.minecraft.world.World contextWorld;
	private int contextX;
	private int contextY;
	private int contextZ;
	private NBTTagCompound data;
	private boolean detached;
	private ItemStack[] cachedSlots;

	public BackpackWrapper(ItemStack backpack) {
		this.backpack = backpack;
		this.backpackItem = (BackpackItem) backpack.getItem();
	}

	/** Remembers where this backpack lives so {@link #save()} can write the working copy back to the live stack. */
	public void setContext(net.minecraft.entity.player.EntityPlayer player, net.minecraft.world.World world, int x, int y, int z) {
		this.contextPlayer = player;
		this.contextWorld = world;
		this.contextX = x;
		this.contextY = y;
		this.contextZ = z;
	}

	/**
	 * Detaches this wrapper from the live ItemStack: it keeps a private copy of the whole tag compound so
	 * that 1.7.10 replacing the backing ItemStack (client/server sync, TE sync) cannot wipe upgrade items
	 * mid-session. {@link #save()} writes the copy back, preserving the tick state that the onUpdate / block
	 * tick wrote to the live stack.
	 */
	public void detach() {
		if (!detached) {
			detached = true;
			ItemStack live = resolveLiveStack();
			data = live.hasTagCompound() ? (NBTTagCompound) live.getTagCompound().copy() : new NBTTagCompound();
			if (!data.hasKey(CONTENTS_UUID_TAG)) {
				data.setString(CONTENTS_UUID_TAG, UUID.randomUUID().toString());
			}
			if (live.hasTagCompound()) {
				live.getTagCompound().setString(CONTENTS_UUID_TAG, data.getString(CONTENTS_UUID_TAG));
			}
		}
	}

	/** Writes the working copy back to the current live stack (only used by a detached container wrapper). */
	public void save() {
		if (!detached || data == null) {
			return;
		}
		if (cachedSlots != null) {
			NBTTagList list = new NBTTagList();
			for (int i = 0; i < getSizeInventory(); i++) {
				NBTTagCompound itemTag = new NBTTagCompound();
				if (cachedSlots[i] != null) {
					cachedSlots[i].writeToNBT(itemTag);
				}
				list.appendTag(itemTag);
			}
			data.setTag(INVENTORY_TAG, list);
		}
		ItemStack target = resolveLiveStack();
		if (target == null) {
			return;
		}
		NBTTagCompound tag = target.hasTagCompound() ? target.getTagCompound() : new NBTTagCompound();
		if (!target.hasTagCompound()) {
			target.setTagCompound(tag);
		}
		// Write the detached persistent tags (inventory, upgradeInventory, colors, contents UUID...) to the
		// live stack, but leave the live stack's upgradeSettings untouched: the cooking/jukebox tick writes
		// those to the live stack directly and save() must not overwrite them with the stale snapshot.
		for (Object keyObj : data.func_150296_c()) {
			String key = (String) keyObj;
			if (!key.equals(UPGRADE_SETTINGS_TAG)) {
				tag.setTag(key, data.getTag(key).copy());
			}
		}
		if (contextWorld != null && contextY >= 0 && !contextWorld.isRemote) {
			net.minecraft.tileentity.TileEntity te = contextWorld.getTileEntity(contextX, contextY, contextZ);
			if (te != null) {
				te.markDirty();
			}
		}
	}


	private ItemStack resolveLiveStack() {
		if (contextWorld != null && contextPlayer != null) {
			ItemStack current = net.p3pp3rf1y.sophisticatedbackpacks.common.gui.GuiHandler.findItemStack(
					contextPlayer, contextWorld, contextX, contextY, contextZ);
			if (current != null) {
				return current;
			}
		}
		return backpack;
	}

	public ItemStack getBackpack() {
		return resolveLiveStack();
	}

	public BackpackItem getBackpackItem() {
		return backpackItem;
	}

	private NBTTagCompound getOrCreateTag() {
		if (detached) {
			return data;
		}
		ItemStack live = resolveLiveStack();
		if (!live.hasTagCompound()) {
			live.setTagCompound(new NBTTagCompound());
		}
		return live.getTagCompound();
	}

	/** Tag for non-item settings (upgrade settings, colors, open tab...). Always the live stack, so the container and the tick share it. */
	private NBTTagCompound getSettingsTag() {
		ItemStack live = resolveLiveStack();
		if (!live.hasTagCompound()) {
			live.setTagCompound(new NBTTagCompound());
		}
		return live.getTagCompound();
	}

	// -- contents UUID (used for tooltip / clone identity) --

	public UUID getContentsUuid() {
		NBTTagCompound tag = getOrCreateTag();
		if (!tag.hasKey(CONTENTS_UUID_TAG)) {
			tag.setString(CONTENTS_UUID_TAG, UUID.randomUUID().toString());
		}
		return UUID.fromString(tag.getString(CONTENTS_UUID_TAG));
	}

	// -- colors --

	public int getClothColor() {
		NBTTagCompound tag = getOrCreateTag();
		return tag.hasKey(CLOTH_COLOR_TAG) ? tag.getInteger(CLOTH_COLOR_TAG) : DEFAULT_CLOTH_COLOR;
	}

	public int getBorderColor() {
		NBTTagCompound tag = getOrCreateTag();
		return tag.hasKey(BORDER_COLOR_TAG) ? tag.getInteger(BORDER_COLOR_TAG) : DEFAULT_BORDER_COLOR;
	}

	public void setClothColor(int color) {
		getOrCreateTag().setInteger(CLOTH_COLOR_TAG, color);
	}

	public void setBorderColor(int color) {
		getOrCreateTag().setInteger(BORDER_COLOR_TAG, color);
	}

	public void setColors(int clothColor, int borderColor) {
		setClothColor(clothColor);
		setBorderColor(borderColor);
	}

	// -- open tab / sort --

	public int getOpenTabId() {
		NBTTagCompound tag = getOrCreateTag();
		return tag.hasKey(OPEN_TAB_ID_TAG) ? tag.getInteger(OPEN_TAB_ID_TAG) : -1;
	}

	public void setOpenTabId(int tabId) {
		getOrCreateTag().setInteger(OPEN_TAB_ID_TAG, tabId);
	}

	public String getSortBy() {
		NBTTagCompound tag = getOrCreateTag();
		return tag.hasKey(SORT_BY_TAG) ? tag.getString(SORT_BY_TAG) : "NAME";
	}

	public void setSortBy(String sortBy) {
		getOrCreateTag().setString(SORT_BY_TAG, sortBy);
	}

	// -- main inventory (IInventory) --

	private NBTTagList getInventoryList() {
		NBTTagCompound tag = getOrCreateTag();
		NBTTagList list = tag.getTagList(INVENTORY_TAG, 10);
		int size = getSizeInventory();
		if (list.tagCount() < size) {
			// grow (e.g. upgrading to a bigger backpack): keep existing items, pad the rest
			NBTTagList padded = new NBTTagList();
			for (int i = 0; i < list.tagCount(); i++) {
				padded.appendTag(list.getCompoundTagAt(i).copy());
			}
			while (padded.tagCount() < size) {
				padded.appendTag(new NBTTagCompound());
			}
			tag.setTag(INVENTORY_TAG, padded);
			return padded;
		}
		if (list.tagCount() > size) {
			NBTTagList trimmed = new NBTTagList();
			for (int i = 0; i < size; i++) {
				trimmed.appendTag(list.getCompoundTagAt(i).copy());
			}
			tag.setTag(INVENTORY_TAG, trimmed);
			return trimmed;
		}
		return list;
	}

	@Override
	public int getSizeInventory() {
		return backpackItem.getNumberOfSlots();
	}

	public int getNumberOfUpgradeSlots() {
		return backpackItem.getNumberOfUpgradeSlots();
	}

	@Override
	public ItemStack getStackInSlot(int slot) {
		if (slot < 0 || slot >= getSizeInventory()) {
			return null;
		}
		if (cachedSlots == null) {
			loadCachedSlots();
		}
		return cachedSlots[slot];
	}

	private void loadCachedSlots() {
		int size = getSizeInventory();
		cachedSlots = new ItemStack[size];
		NBTTagList list = getInventoryList();
		for (int i = 0; i < size; i++) {
			NBTTagCompound itemTag = list.getCompoundTagAt(i);
			cachedSlots[i] = itemTag.hasNoTags() ? null : ItemStack.loadItemStackFromNBT(itemTag);
		}
	}

	private void writeSlotToNbt(int slot, ItemStack stack) {
		NBTTagList list = getInventoryList();
		NBTTagCompound itemTag = new NBTTagCompound();
		if (stack != null) {
			stack.writeToNBT(itemTag);
		}
		list.func_150304_a(slot, itemTag);
	}

	@Override
	public ItemStack decrStackSize(int slot, int amount) {
		ItemStack stack = getStackInSlot(slot);
		if (stack == null) {
			return null;
		}
		if (stack.stackSize <= amount) {
			cachedSlots[slot] = null;
			writeSlotToNbt(slot, null);
			return stack;
		}
		ItemStack result = stack.splitStack(amount);
		if (stack.stackSize == 0) {
			cachedSlots[slot] = null;
			writeSlotToNbt(slot, null);
		} else {
			writeSlotToNbt(slot, stack);
		}
		markDirty();
		return result;
	}

	@Override
	public ItemStack getStackInSlotOnClosing(int slot) {
		ItemStack stack = getStackInSlot(slot);
		cachedSlots[slot] = null;
		writeSlotToNbt(slot, null);
		return stack;
	}

	@Override
	public void setInventorySlotContents(int slot, ItemStack stack) {
		if (slot < 0 || slot >= getSizeInventory()) {
			return;
		}
		if (cachedSlots == null) {
			loadCachedSlots();
		}
		cachedSlots[slot] = stack == null ? null : stack.copy();
		writeSlotToNbt(slot, cachedSlots[slot]);
		markDirty();
	}

	@Override
	public String getInventoryName() {
		return resolveLiveStack().getDisplayName();
	}

	@Override
	public boolean hasCustomInventoryName() {
		return resolveLiveStack().hasDisplayName();
	}

	@Override
	public int getInventoryStackLimit() {
		return 64 * getStackMultiplier();
	}

	public int getStackMultiplier() {
		int multiplier = 1;
		IInventory upgradeInv = getUpgradeInventory();
		for (int i = 0; i < upgradeInv.getSizeInventory(); i++) {
			ItemStack stack = upgradeInv.getStackInSlot(i);
			if (stack != null && stack.getItem() instanceof net.p3pp3rf1y.sophisticatedbackpacks.upgrades.StackUpgradeItem) {
				multiplier = Math.max(multiplier, ((net.p3pp3rf1y.sophisticatedbackpacks.upgrades.StackUpgradeItem) stack.getItem()).getStackSizeMultiplier());
			}
		}
		return multiplier;
	}

	/** Upgrade-wrapper settings compound (per upgrade slot). Lives on the live stack so the container and the tick share it. */
	public NBTTagCompound getUpgradeSettingsForSlot(int slot) {
		NBTTagCompound tag = getSettingsTag();
		NBTTagCompound settings = tag.hasKey(UPGRADE_SETTINGS_TAG) ? tag.getCompoundTag(UPGRADE_SETTINGS_TAG) : new NBTTagCompound();
		String key = Integer.toString(slot);
		if (!settings.hasKey(key)) {
			settings.setTag(key, new NBTTagCompound());
		}
		tag.setTag(UPGRADE_SETTINGS_TAG, settings);
		return settings.getCompoundTag(key);
	}

	private net.p3pp3rf1y.sophisticatedbackpacks.upgrades.BackpackUpgradeHandler upgradeHandler;

	public net.p3pp3rf1y.sophisticatedbackpacks.upgrades.BackpackUpgradeHandler getUpgradeHandler() {
		if (upgradeHandler == null) {
			upgradeHandler = new net.p3pp3rf1y.sophisticatedbackpacks.upgrades.BackpackUpgradeHandler(this);
		}
		return upgradeHandler;
	}

	/** Fluid handler for the backpack item (empty when no tank upgrade is present). */
	public net.minecraftforge.fluids.IFluidHandler getFluidHandler() {
		return new BackpackFluidHandler(this);
	}

	/** Energy storage for the backpack item (null when no battery upgrade is present). */
	public net.p3pp3rf1y.sophisticatedbackpacks.api.IEnergyStorage getEnergyStorage() {
		for (net.p3pp3rf1y.sophisticatedbackpacks.upgrades.UpgradeWrapperBase upgrade
				: getUpgradeHandler().getWrappersThatImplement(net.p3pp3rf1y.sophisticatedbackpacks.api.IEnergyStorage.class)) {
			return (net.p3pp3rf1y.sophisticatedbackpacks.api.IEnergyStorage) upgrade;
		}
		return null;
	}

	@Override
	public void markDirty() {
		if (contextWorld != null && contextY >= 0 && !contextWorld.isRemote) {
			net.minecraft.tileentity.TileEntity te = contextWorld.getTileEntity(contextX, contextY, contextZ);
			if (te != null) {
				te.markDirty();
			}
		}
	}

	@Override
	public boolean isUseableByPlayer(EntityPlayer player) {
		return true;
	}

	@Override
	public void openInventory() {
	}

	@Override
	public void closeInventory() {
	}

	@Override
	public boolean isItemValidForSlot(int slot, ItemStack stack) {
		if (stack.getItem() instanceof BackpackItem) {
			return getUpgradeHandler().hasUpgrade(net.p3pp3rf1y.sophisticatedbackpacks.upgrades.UpgradeType.INCEPTION);
		}
		return true;
	}

	// -- upgrade inventory --

	public UpgradeInventory getUpgradeInventory() {
		return new UpgradeInventory();
	}

	public class UpgradeInventory implements IInventory {
		private NBTTagList getUpgradeList() {
			NBTTagCompound tag = getOrCreateTag();
			NBTTagList list = tag.getTagList(UPGRADE_INVENTORY_TAG, 10);
			int size = getSizeInventory();
			if (list.tagCount() < size) {
				// grow (e.g. upgrading to a bigger backpack): keep existing upgrades, pad the rest
				NBTTagList padded = new NBTTagList();
				for (int i = 0; i < list.tagCount(); i++) {
					padded.appendTag(list.getCompoundTagAt(i).copy());
				}
				while (padded.tagCount() < size) {
					padded.appendTag(new NBTTagCompound());
				}
				tag.setTag(UPGRADE_INVENTORY_TAG, padded);
				return padded;
			}
			if (list.tagCount() > size) {
				NBTTagList trimmed = new NBTTagList();
				for (int i = 0; i < size; i++) {
					trimmed.appendTag(list.getCompoundTagAt(i).copy());
				}
				tag.setTag(UPGRADE_INVENTORY_TAG, trimmed);
				return trimmed;
			}
			return list;
		}

		@Override
		public int getSizeInventory() {
			return backpackItem.getNumberOfUpgradeSlots();
		}

		@Override
		public ItemStack getStackInSlot(int slot) {
			if (slot < 0 || slot >= getSizeInventory()) {
				return null;
			}
			NBTTagCompound itemTag = getUpgradeList().getCompoundTagAt(slot);
			if (itemTag.hasNoTags()) {
				return null;
			}
			return ItemStack.loadItemStackFromNBT(itemTag);
		}

		@Override
		public ItemStack decrStackSize(int slot, int amount) {
			ItemStack stack = getStackInSlot(slot);
			if (stack == null) {
				return null;
			}
			if (stack.stackSize <= amount) {
				setInventorySlotContents(slot, null);
				return stack;
			}
			ItemStack result = stack.splitStack(amount);
			if (stack.stackSize == 0) {
				setInventorySlotContents(slot, null);
			} else {
				setInventorySlotContents(slot, stack);
			}
			markDirty();
			return result;
		}

		@Override
		public ItemStack getStackInSlotOnClosing(int slot) {
			ItemStack stack = getStackInSlot(slot);
			setInventorySlotContents(slot, null);
			return stack;
		}

		@Override
		public void setInventorySlotContents(int slot, ItemStack stack) {
			NBTTagList list = getUpgradeList();
			NBTTagCompound itemTag = new NBTTagCompound();
			if (stack != null) {
				stack.writeToNBT(itemTag);
			}
			list.func_150304_a(slot, itemTag);
			markDirty();
		}

		@Override
		public String getInventoryName() {
			return resolveLiveStack().getDisplayName() + ".upgrades";
		}

		@Override
		public boolean hasCustomInventoryName() {
			return false;
		}

		@Override
		public int getInventoryStackLimit() {
			return 1;
		}

		@Override
		public void markDirty() {
		}

		@Override
		public boolean isUseableByPlayer(EntityPlayer player) {
			return true;
		}

		@Override
		public void openInventory() {
		}

		@Override
		public void closeInventory() {
		}

		@Override
		public boolean isItemValidForSlot(int slot, ItemStack stack) {
			return stack.getItem() instanceof net.p3pp3rf1y.sophisticatedbackpacks.upgrades.UpgradeItemBase;
		}
	}

	/** Deep-copies the backpack item (fresh contents UUID). */
	public ItemStack cloneBackpack() {
		ItemStack copy = resolveLiveStack().copy();
		if (copy.hasTagCompound()) {
			NBTTagCompound tag = (NBTTagCompound) copy.getTagCompound().copy();
			tag.removeTag(CONTENTS_UUID_TAG);
			copy.setTagCompound(tag);
		}
		return copy;
	}

	/** Merges stacks and sorts the inventory by the configured sort mode (NAME or COUNT). */
	public void sort() {
		int limit = getInventoryStackLimit();
		List<ItemStack> stacks = new ArrayList<ItemStack>();
		for (int i = 0; i < getSizeInventory(); i++) {
			ItemStack stack = getStackInSlot(i);
			if (stack != null) {
				stacks.add(stack);
				setInventorySlotContents(i, null);
			}
		}

		// merge
		for (int i = 0; i < stacks.size(); i++) {
			ItemStack a = stacks.get(i);
			if (a == null) {
				continue;
			}
			int max = Math.min(limit, a.getMaxStackSize());
			for (int j = i + 1; j < stacks.size(); j++) {
				ItemStack b = stacks.get(j);
				if (b != null && a.stackSize < max && a.isItemEqual(b) && ItemStack.areItemStackTagsEqual(a, b)) {
					int move = Math.min(b.stackSize, max - a.stackSize);
					a.stackSize += move;
					b.stackSize -= move;
					if (b.stackSize <= 0) {
						stacks.set(j, null);
					}
				}
			}
		}

		List<ItemStack> nonNull = new ArrayList<ItemStack>();
		for (ItemStack stack : stacks) {
			if (stack != null) {
				nonNull.add(stack);
			}
		}
		String sortBy = getSortBy();
		Comparator<ItemStack> comparator;
		if ("COUNT".equals(sortBy)) {
			comparator = new Comparator<ItemStack>() {
				@Override
				public int compare(ItemStack a, ItemStack b) {
					int diff = b.stackSize - a.stackSize;
					if (diff != 0) {
						return diff;
					}
					return a.getDisplayName().compareTo(b.getDisplayName());
				}
			};
		} else {
			// NAME (default) — by display name, then item damage
			comparator = new Comparator<ItemStack>() {
				@Override
				public int compare(ItemStack a, ItemStack b) {
					int diff = a.getDisplayName().compareTo(b.getDisplayName());
					if (diff != 0) {
						return diff;
					}
					return a.getItemDamage() - b.getItemDamage();
				}
			};
		}
		Collections.sort(nonNull, comparator);

		int index = 0;
		for (ItemStack stack : nonNull) {
			if (index >= getSizeInventory()) {
				break;
			}
			setInventorySlotContents(index++, stack);
		}
	}
}
