package net.p3pp3rf1y.sophisticatedbackpacks.common.gui;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ICrafting;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.upgrades.UpgradeItemBase;
import net.p3pp3rf1y.sophisticatedbackpacks.upgrades.UpgradeType;
import net.p3pp3rf1y.sophisticatedbackpacks.upgrades.battery.BatteryUpgradeWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.upgrades.cooking.CookingLogic;
import net.p3pp3rf1y.sophisticatedbackpacks.upgrades.filter.FilterLogic;
import net.p3pp3rf1y.sophisticatedbackpacks.upgrades.jukebox.JukeboxUpgradeWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.upgrades.tank.TankUpgradeWrapper;

public class BackpackContainer extends Container {
	public static final int MAIN_SLOT_X = 8;
	public static final int MAIN_SLOT_Y = 18;
	public static final int SLOT_BACKGROUND_X = 7;
	public static final int SLOT_BACKGROUND_Y = 17;
	public static final int UPGRADE_SLOT_X = -15;
	public static final int TAB_PANEL_GAP = 26;
	public static final int TAB_PANEL_WIDTH = 76;

	private final BackpackWrapper wrapper;
	private final int upgradeSlotCount;
	private final int backpackSlotCount;
	private final int backpackSlotsStart;
	private final int playerSlotsStart;
	private final int cookingSlotsStart;
	private final int filterSlotsStart;
	private final int jukeboxSlotsStart;

	private final CookingInventory cookingInventory = new CookingInventory();
	private final FilterInventory filterInventory = new FilterInventory();
	private final JukeboxInventory jukeboxInventory = new JukeboxInventory();
	private final Slot cookingInputSlot;
	private final Slot cookingFuelSlot;
	private final Slot cookingOutputSlot;
	private final Slot[] filterSlots = new Slot[FilterInventory.MAX_FILTER_SLOTS];
	private final Slot jukeboxSlot;

	public boolean cookingSlotsVisible;
	public boolean filterSlotsVisible;
	public boolean jukeboxSlotsVisible;
	public int openFilterSlotCount;
	public int openFilterSlotsInRow;

	public int cookTime;
	public int cookTimeTotal = 1;
	public int burnTime;

	public TankUpgradeWrapper openTank;
	public BatteryUpgradeWrapper openBattery;
	public int tankFluidAmount;
	public int tankCapacity;
	public int batteryEnergy;
	public int batteryMaxEnergy;

	public BackpackContainer(InventoryPlayer playerInventory, BackpackWrapper wrapper) {
		this.wrapper = wrapper;
		this.upgradeSlotCount = wrapper.getNumberOfUpgradeSlots();
		this.backpackSlotCount = wrapper.getSizeInventory();
		this.backpackSlotsStart = upgradeSlotCount;
		this.playerSlotsStart = upgradeSlotCount + backpackSlotCount;
		this.cookingSlotsStart = playerSlotsStart + 36;
		this.filterSlotsStart = cookingSlotsStart + 3;
		this.jukeboxSlotsStart = filterSlotsStart + FilterInventory.MAX_FILTER_SLOTS;

		// upgrade slots (vertical column on the left side of the panel)
		for (int i = 0; i < upgradeSlotCount; i++) {
			addSlotToContainer(new UpgradeSlot(wrapper.getUpgradeInventory(), i, UPGRADE_SLOT_X, getUpgradeSlotY(i)));
		}

		// backpack inventory slots
		int columns = getColumns();
		int rows = getNumberOfRows();
		for (int r = 0; r < rows; r++) {
			for (int c = 0; c < columns; c++) {
				int index = r * columns + c;
				if (index >= backpackSlotCount) {
					break;
				}
				addSlotToContainer(new BackpackInventorySlot(wrapper, index, MAIN_SLOT_X + c * 18, MAIN_SLOT_Y + r * 18));
			}
		}

		// player inventory
		int playerY = getPlayerInventoryY();
		int playerX = getPlayerInventoryX();
		for (int r = 0; r < 3; r++) {
			for (int c = 0; c < 9; c++) {
				addSlotToContainer(new Slot(playerInventory, c + r * 9 + 9, playerX + c * 18, playerY + r * 18));
			}
		}
		for (int c = 0; c < 9; c++) {
			addSlotToContainer(new Slot(playerInventory, c, playerX + c * 18, playerY + 58));
		}

		// cooking tab slots
		int cookX = getTabPanelX();
		cookingInputSlot = addSlotToContainer(new Slot(cookingInventory, 0, cookX, 18));
		cookingFuelSlot = addSlotToContainer(new Slot(cookingInventory, 1, cookX, 54));
		cookingOutputSlot = addSlotToContainer(new OutputSlot(cookingInventory, 2, cookX + 36, 36));

		// filter tab slots
		for (int i = 0; i < FilterInventory.MAX_FILTER_SLOTS; i++) {
			filterSlots[i] = addSlotToContainer(new Slot(filterInventory, i, 0, 0));
		}

		// jukebox tab slot
		jukeboxSlot = addSlotToContainer(new Slot(jukeboxInventory, 0, 0, 0));

		refreshOpenTab();
	}

	public BackpackWrapper getWrapper() {
		return wrapper;
	}

	public int getColumns() {
		return backpackSlotCount > 81 ? 12 : 9;
	}

	public int getNumberOfRows() {
		return (int) Math.ceil((double) backpackSlotCount / getColumns());
	}

	/** Panel width matching the 1.16 background texture (slotsOnLine * 18 + 14). */
	public int getPanelWidth() {
		return getColumns() * 18 + 14;
	}

	/** Player inventory x offset: 9-wide panels use 8, 12-wide panels shift right by 27. */
	public int getPlayerInventoryX() {
		return MAIN_SLOT_X + (getColumns() == 12 ? 27 : 0);
	}

	public int getPlayerInventoryY() {
		return getNumberOfRows() * 18 + 32;
	}

	/** Upgrade slots stack upward from the bottom of the backpack slot area (1.16 behaviour). */
	public int getUpgradeSlotY(int slotIndex) {
		return getNumberOfRows() * 18 + 18 - 22 * upgradeSlotCount + slotIndex * 22;
	}

	public int getUpgradeSlotCount() {
		return upgradeSlotCount;
	}

	public int getBackpackSlotCount() {
		return backpackSlotCount;
	}

	public int getTabPanelX() {
		return getPanelWidth() + TAB_PANEL_GAP;
	}

	public CookingLogic getOpenCookingLogic() {
		return cookingInventory.getLogic();
	}

	public FilterLogic getOpenFilterLogic() {
		return filterInventory.getLogic();
	}

	public void toggleOpenTab(int slotIndex) {
		int current = wrapper.getOpenTabId();
		wrapper.setOpenTabId(current == slotIndex ? -1 : slotIndex);
		refreshOpenTab();
	}

	private void refreshOpenTab() {
		int tabId = wrapper.getOpenTabId();
		if (tabId >= 0 && tabId < upgradeSlotCount) {
			ItemStack upgradeStack = wrapper.getUpgradeInventory().getStackInSlot(tabId);
			if (upgradeStack != null && upgradeStack.getItem() instanceof UpgradeItemBase) {
				UpgradeType type = ((UpgradeItemBase) upgradeStack.getItem()).getUpgradeType();
				CookingLogic.RecipeType recipeType = getRecipeType(type);
				if (recipeType != null) {
					cookingInventory.setLogic(new CookingLogic(wrapper, tabId, recipeType));
					setCookingSlotsVisible(true);
					filterInventory.setLogic(null);
					setFilterSlotsVisible(0, 1);
					jukeboxInventory.setJukebox(null);
					setJukeboxSlotsVisible(false);
					openTank = null;
					openBattery = null;
					return;
				}
				int filterSlotCount = FilterLogic.getFilterSlotCount(type);
				if (filterSlotCount > 0) {
					filterInventory.setLogic(new FilterLogic(wrapper, tabId, filterSlotCount));
					openFilterSlotCount = filterSlotCount;
					openFilterSlotsInRow = FilterLogic.getFilterSlotsInRow(type);
					setFilterSlotsVisible(filterSlotCount, openFilterSlotsInRow);
					cookingInventory.setLogic(null);
					setCookingSlotsVisible(false);
					jukeboxInventory.setJukebox(null);
					setJukeboxSlotsVisible(false);
					openTank = null;
					openBattery = null;
					return;
				}
				if (type == UpgradeType.JUKEBOX) {
					jukeboxInventory.setJukebox(new JukeboxUpgradeWrapper(wrapper, tabId, type));
					setJukeboxSlotsVisible(true);
					cookingInventory.setLogic(null);
					setCookingSlotsVisible(false);
					filterInventory.setLogic(null);
					setFilterSlotsVisible(0, 1);
					openTank = null;
					openBattery = null;
					return;
				}
				if (type == UpgradeType.TANK) {
					openTank = new TankUpgradeWrapper(wrapper, tabId, type);
					openBattery = null;
					hideAllTabSlots();
					return;
				}
				if (type == UpgradeType.BATTERY) {
					openBattery = new BatteryUpgradeWrapper(wrapper, tabId, type);
					openTank = null;
					hideAllTabSlots();
					return;
				}
			}
		}
		openTank = null;
		openBattery = null;
		hideAllTabSlots();
	}

	private void hideAllTabSlots() {
		cookingInventory.setLogic(null);
		setCookingSlotsVisible(false);
		filterInventory.setLogic(null);
		setFilterSlotsVisible(0, 1);
		jukeboxInventory.setJukebox(null);
		setJukeboxSlotsVisible(false);
	}

	private static CookingLogic.RecipeType getRecipeType(UpgradeType type) {
		switch (type) {
			case SMELTING:
			case AUTO_SMELTING:
				return CookingLogic.RecipeType.SMELTING;
			case SMOKING:
			case AUTO_SMOKING:
				return CookingLogic.RecipeType.SMOKING;
			case BLASTING:
			case AUTO_BLASTING:
				return CookingLogic.RecipeType.BLASTING;
			default:
				return null;
		}
	}

	private void setCookingSlotsVisible(boolean visible) {
		cookingSlotsVisible = visible;
		int off = -10000;
		int cookX = getTabPanelX();
		cookingInputSlot.xDisplayPosition = visible ? cookX : off;
		cookingInputSlot.yDisplayPosition = visible ? 18 : off;
		cookingFuelSlot.xDisplayPosition = visible ? cookX : off;
		cookingFuelSlot.yDisplayPosition = visible ? 54 : off;
		cookingOutputSlot.xDisplayPosition = visible ? cookX + 36 : off;
		cookingOutputSlot.yDisplayPosition = visible ? 36 : off;
	}

	private void setFilterSlotsVisible(int slotCount, int slotsInRow) {
		filterSlotsVisible = slotCount > 0;
		int off = -10000;
		int panelX = getTabPanelX();
		for (int i = 0; i < filterSlots.length; i++) {
			if (slotCount > 0 && i < slotCount) {
				int row = i / slotsInRow;
				int col = i % slotsInRow;
				filterSlots[i].xDisplayPosition = panelX + col * 18;
				filterSlots[i].yDisplayPosition = 18 + row * 18;
			} else {
				filterSlots[i].xDisplayPosition = off;
				filterSlots[i].yDisplayPosition = off;
			}
		}
	}

	private void setJukeboxSlotsVisible(boolean visible) {
		jukeboxSlotsVisible = visible;
		int off = -10000;
		jukeboxSlot.xDisplayPosition = visible ? getTabPanelX() : off;
		jukeboxSlot.yDisplayPosition = visible ? 18 : off;
	}

	@Override
	public boolean canInteractWith(EntityPlayer player) {
		return wrapper.isUseableByPlayer(player);
	}

	@Override
	public ItemStack slotClick(int slotId, int clickedButton, int mode, EntityPlayer player) {
		// right-clicking an upgrade slot with an empty cursor toggles its settings panel
		if (slotId >= 0 && slotId < upgradeSlotCount && mode == 0 && clickedButton == 1
				&& player.inventory.getItemStack() == null) {
			toggleOpenTab(slotId);
			return null;
		}
		ItemStack result = super.slotClick(slotId, clickedButton, mode, player);
		if (slotId >= 0 && slotId < upgradeSlotCount) {
			ItemStack upgradeStack = wrapper.getUpgradeInventory().getStackInSlot(slotId);
			boolean hasSettings = upgradeStack != null && upgradeStack.getItem() instanceof UpgradeItemBase
					&& hasSettings(((UpgradeItemBase) upgradeStack.getItem()).getUpgradeType());
			if (hasSettings) {
				wrapper.setOpenTabId(slotId);
			} else if (wrapper.getOpenTabId() == slotId) {
				wrapper.setOpenTabId(-1);
			}
			refreshOpenTab();
		}
		return result;
	}

	private static boolean hasSettings(UpgradeType type) {
		return getRecipeType(type) != null || FilterLogic.getFilterSlotCount(type) > 0 || type == UpgradeType.JUKEBOX
				|| type == UpgradeType.TANK || type == UpgradeType.BATTERY;
	}

	@Override
	public ItemStack transferStackInSlot(EntityPlayer player, int index) {
		Slot slot = (Slot) inventorySlots.get(index);
		if (slot == null || !slot.getHasStack()) {
			return null;
		}
		ItemStack stack = slot.getStack();
		ItemStack result = stack.copy();

		if (index < upgradeSlotCount) {
			if (!mergeItemStack(stack, playerSlotsStart, playerSlotsStart + 36, true)) {
				return null;
			}
		} else if (index < playerSlotsStart) {
			if (!mergeItemStack(stack, playerSlotsStart, playerSlotsStart + 36, true)) {
				return null;
			}
		} else if (index < cookingSlotsStart) {
			if (stack.getItem() instanceof UpgradeItemBase) {
				if (!mergeItemStack(stack, 0, upgradeSlotCount, false)) {
					if (!mergeItemStack(stack, backpackSlotsStart, playerSlotsStart, false)) {
						return null;
					}
				}
			} else if (!mergeItemStack(stack, backpackSlotsStart, playerSlotsStart, false)) {
				return null;
			}
		} else if (index < filterSlotsStart) {
			if (!cookingSlotsVisible) {
				return null;
			}
			if (!mergeItemStack(stack, playerSlotsStart, playerSlotsStart + 36, true)) {
				return null;
			}
		} else if (index < jukeboxSlotsStart) {
			if (!filterSlotsVisible) {
				return null;
			}
			if (!mergeItemStack(stack, playerSlotsStart, playerSlotsStart + 36, true)) {
				return null;
			}
		} else {
			if (!jukeboxSlotsVisible) {
				return null;
			}
			if (!mergeItemStack(stack, playerSlotsStart, playerSlotsStart + 36, true)) {
				return null;
			}
		}

		if (stack.stackSize == 0) {
			slot.putStack(null);
		} else {
			slot.onSlotChanged();
		}
		slot.onPickupFromSlot(player, stack);
		return result;
	}

	@Override
	public void detectAndSendChanges() {
		super.detectAndSendChanges();
		int logicCookTime = 0;
		int logicCookTimeTotal = 1;
		int logicBurnTime = 0;
		CookingLogic logic = cookingInventory.getLogic();
		if (logic != null) {
			logicCookTime = logic.getCookTime();
			logicCookTimeTotal = logic.getCookTimeTotal();
			logicBurnTime = logic.getBurnTime();
		}
		int logicTankFluid = openTank != null && openTank.getFluid() != null ? openTank.getFluid().amount : 0;
		int logicTankCapacity = openTank != null ? openTank.getCapacity() : 0;
		int logicBatteryEnergy = openBattery != null ? openBattery.getEnergyStored() : 0;
		int logicBatteryMax = openBattery != null ? openBattery.getMaxEnergyStored() : 0;
		for (Object crafterObject : crafters) {
			ICrafting crafter = (ICrafting) crafterObject;
			if (logicCookTime != cookTime) {
				crafter.sendProgressBarUpdate(this, 0, logicCookTime);
			}
			if (logicCookTimeTotal != cookTimeTotal) {
				crafter.sendProgressBarUpdate(this, 1, logicCookTimeTotal);
			}
			if (logicBurnTime != burnTime) {
				crafter.sendProgressBarUpdate(this, 2, logicBurnTime);
			}
			if (logicTankFluid != tankFluidAmount) {
				crafter.sendProgressBarUpdate(this, 3, logicTankFluid);
			}
			if (logicTankCapacity != tankCapacity) {
				crafter.sendProgressBarUpdate(this, 4, logicTankCapacity);
			}
			if (logicBatteryEnergy != batteryEnergy) {
				crafter.sendProgressBarUpdate(this, 5, logicBatteryEnergy);
			}
			if (logicBatteryMax != batteryMaxEnergy) {
				crafter.sendProgressBarUpdate(this, 6, logicBatteryMax);
			}
		}
		cookTime = logicCookTime;
		cookTimeTotal = logicCookTimeTotal;
		burnTime = logicBurnTime;
		tankFluidAmount = logicTankFluid;
		tankCapacity = logicTankCapacity;
		batteryEnergy = logicBatteryEnergy;
		batteryMaxEnergy = logicBatteryMax;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void updateProgressBar(int id, int value) {
		switch (id) {
			case 0:
				cookTime = value;
				break;
			case 1:
				cookTimeTotal = value;
				break;
			case 2:
				burnTime = value;
				break;
			case 3:
				tankFluidAmount = value;
				break;
			case 4:
				tankCapacity = value;
				break;
			case 5:
				batteryEnergy = value;
				break;
			case 6:
				batteryMaxEnergy = value;
				break;
			default:
				break;
		}
	}

	private static class UpgradeSlot extends Slot {
		UpgradeSlot(net.minecraft.inventory.IInventory inventory, int slotIndex, int x, int y) {
			super(inventory, slotIndex, x, y);
		}

		@Override
		public boolean isItemValid(ItemStack stack) {
			return stack.getItem() instanceof UpgradeItemBase;
		}
	}

	private static class OutputSlot extends Slot {
		OutputSlot(net.minecraft.inventory.IInventory inventory, int slotIndex, int x, int y) {
			super(inventory, slotIndex, x, y);
		}

		@Override
		public boolean isItemValid(ItemStack stack) {
			return false;
		}
	}
}
