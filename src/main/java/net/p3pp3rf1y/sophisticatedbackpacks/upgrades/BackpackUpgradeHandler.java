package net.p3pp3rf1y.sophisticatedbackpacks.upgrades;

import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.upgrades.battery.BatteryUpgradeWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.upgrades.compacting.CompactingUpgradeWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.upgrades.cooking.AutoCookingUpgradeWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.upgrades.cooking.CookingLogic;
import net.p3pp3rf1y.sophisticatedbackpacks.upgrades.cooking.CookingUpgradeWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.upgrades.deposit.DepositUpgradeWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.upgrades.feeding.FeedingUpgradeWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.upgrades.filter.FilterLogic;
import net.p3pp3rf1y.sophisticatedbackpacks.upgrades.inception.InceptionUpgradeWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.upgrades.jukebox.JukeboxUpgradeWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.upgrades.magnet.MagnetUpgradeWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.upgrades.pickup.PickupUpgradeWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.upgrades.pump.PumpUpgradeWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.upgrades.refill.RefillUpgradeWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.upgrades.restock.RestockUpgradeWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.upgrades.stack.StackUpgradeWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.upgrades.tank.TankUpgradeWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.upgrades.toolswapper.ToolSwapperUpgradeWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.upgrades.voiding.VoidUpgradeWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.upgrades.xppump.XpPumpUpgradeWrapper;

import java.util.ArrayList;
import java.util.List;

/**
 * Manages the upgrade slots of a backpack and creates per-slot wrapper instances on demand.
 */
public class BackpackUpgradeHandler {
	private final BackpackWrapper backpackWrapper;

	public BackpackUpgradeHandler(BackpackWrapper backpackWrapper) {
		this.backpackWrapper = backpackWrapper;
	}

	public IInventory getUpgradeInventory() {
		return backpackWrapper.getUpgradeInventory();
	}

	public List<UpgradeWrapperBase> getWrappers() {
		List<UpgradeWrapperBase> wrappers = new ArrayList<UpgradeWrapperBase>();
		IInventory inv = getUpgradeInventory();
		for (int i = 0; i < inv.getSizeInventory(); i++) {
			ItemStack stack = inv.getStackInSlot(i);
			if (stack != null && stack.getItem() instanceof UpgradeItemBase) {
				wrappers.add(createWrapper(((UpgradeItemBase) stack.getItem()).getUpgradeType(), i));
			}
		}
		return wrappers;
	}

	public List<UpgradeWrapperBase> getWrappersThatImplement(Class<?> interfaceClass) {
		List<UpgradeWrapperBase> result = new ArrayList<UpgradeWrapperBase>();
		for (UpgradeWrapperBase wrapper : getWrappers()) {
			if (interfaceClass.isInstance(wrapper)) {
				result.add(wrapper);
			}
		}
		return result;
	}

	public boolean hasUpgrade(UpgradeType type) {
		for (UpgradeWrapperBase wrapper : getWrappers()) {
			if (wrapper.getType() == type) {
				return true;
			}
		}
		return false;
	}

	/** Returns the wrapper for the upgrade in the given slot, or null if the slot is empty. */
	public UpgradeWrapperBase getWrapperForSlot(int slot) {
		ItemStack stack = getUpgradeInventory().getStackInSlot(slot);
		if (stack != null && stack.getItem() instanceof UpgradeItemBase) {
			return createWrapper(((UpgradeItemBase) stack.getItem()).getUpgradeType(), slot);
		}
		return null;
	}

	private UpgradeWrapperBase createWrapper(UpgradeType type, int slot) {
		switch (type) {
			case PICKUP:
			case ADVANCED_PICKUP:
				return new PickupUpgradeWrapper(backpackWrapper, slot, type, FilterLogic.getFilterSlotCount(type));
			case MAGNET:
			case ADVANCED_MAGNET:
				return new MagnetUpgradeWrapper(backpackWrapper, slot, type, FilterLogic.getFilterSlotCount(type));
			case FEEDING:
			case ADVANCED_FEEDING:
				return new FeedingUpgradeWrapper(backpackWrapper, slot, type, FilterLogic.getFilterSlotCount(type));
			case VOID:
			case ADVANCED_VOID:
				return new VoidUpgradeWrapper(backpackWrapper, slot, type, FilterLogic.getFilterSlotCount(type));
			case REFILL:
				return new RefillUpgradeWrapper(backpackWrapper, slot, type, FilterLogic.getFilterSlotCount(type));
			case RESTOCK:
			case ADVANCED_RESTOCK:
				return new RestockUpgradeWrapper(backpackWrapper, slot, type, FilterLogic.getFilterSlotCount(type));
			case DEPOSIT:
			case ADVANCED_DEPOSIT:
				return new DepositUpgradeWrapper(backpackWrapper, slot, type, FilterLogic.getFilterSlotCount(type));
			case INCEPTION:
				return new InceptionUpgradeWrapper(backpackWrapper, slot, type);
			case JUKEBOX:
				return new JukeboxUpgradeWrapper(backpackWrapper, slot, type);
			case COMPACTING:
			case ADVANCED_COMPACTING:
				return new CompactingUpgradeWrapper(backpackWrapper, slot, type, FilterLogic.getFilterSlotCount(type),
						type == UpgradeType.ADVANCED_COMPACTING);
			case TOOL_SWAPPER:
			case ADVANCED_TOOL_SWAPPER:
				return new ToolSwapperUpgradeWrapper(backpackWrapper, slot, type);
			case TANK:
				return new TankUpgradeWrapper(backpackWrapper, slot, type);
			case BATTERY:
				return new BatteryUpgradeWrapper(backpackWrapper, slot, type);
			case PUMP:
			case ADVANCED_PUMP:
				return new PumpUpgradeWrapper(backpackWrapper, slot, type);
			case XP_PUMP:
				return new XpPumpUpgradeWrapper(backpackWrapper, slot, type);
			case STACK_TIER_1:
			case STACK_TIER_2:
			case STACK_TIER_3:
			case STACK_TIER_4:
				return new StackUpgradeWrapper(backpackWrapper, slot, type);
			case SMELTING:
				return new CookingUpgradeWrapper(backpackWrapper, slot, type, CookingLogic.RecipeType.SMELTING);
			case SMOKING:
				return new CookingUpgradeWrapper(backpackWrapper, slot, type, CookingLogic.RecipeType.SMOKING);
			case BLASTING:
				return new CookingUpgradeWrapper(backpackWrapper, slot, type, CookingLogic.RecipeType.BLASTING);
			case AUTO_SMELTING:
				return new AutoCookingUpgradeWrapper(backpackWrapper, slot, type, CookingLogic.RecipeType.SMELTING);
			case AUTO_SMOKING:
				return new AutoCookingUpgradeWrapper(backpackWrapper, slot, type, CookingLogic.RecipeType.SMOKING);
			case AUTO_BLASTING:
				return new AutoCookingUpgradeWrapper(backpackWrapper, slot, type, CookingLogic.RecipeType.BLASTING);
			default:
				return new NoopUpgradeWrapper(backpackWrapper, slot, type);
		}
	}
}
