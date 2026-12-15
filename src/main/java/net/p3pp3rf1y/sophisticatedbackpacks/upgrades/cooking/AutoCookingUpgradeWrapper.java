package net.p3pp3rf1y.sophisticatedbackpacks.upgrades.cooking;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntityFurnace;
import net.minecraft.world.World;
import net.p3pp3rf1y.sophisticatedbackpacks.api.ITickableUpgrade;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.upgrades.UpgradeType;
import net.p3pp3rf1y.sophisticatedbackpacks.upgrades.UpgradeWrapperBase;
import net.p3pp3rf1y.sophisticatedbackpacks.util.InventoryHelper;

/**
 * Auto cooking upgrade: pulls fuel + cookable items from the backpack inventory, cooks them and
 * pushes the result back into the backpack.
 */
public class AutoCookingUpgradeWrapper extends UpgradeWrapperBase implements ITickableUpgrade {
	private final CookingLogic cookingLogic;

	public AutoCookingUpgradeWrapper(BackpackWrapper backpackWrapper, int upgradeSlot, UpgradeType type, CookingLogic.RecipeType recipeType) {
		super(backpackWrapper, upgradeSlot, type);
		this.cookingLogic = new CookingLogic(backpackWrapper, upgradeSlot, recipeType);
	}

	public CookingLogic getCookingLogic() {
		return cookingLogic;
	}

	@Override
	public void tick(EntityPlayer player, World world, double x, double y, double z) {
		pullInput();
		pullFuel();
		cookingLogic.tick();
		pushOutput();
	}

	private void pullInput() {
		if (cookingLogic.getInput() != null) {
			return;
		}
		BackpackWrapper wrapper = getBackpackWrapper();
		for (int i = 0; i < wrapper.getSizeInventory(); i++) {
			ItemStack stack = wrapper.getStackInSlot(i);
			if (stack != null && cookingLogic.getRecipeResult(stack) != null) {
				ItemStack input = stack.copy();
				input.stackSize = 1;
				stack.stackSize--;
				wrapper.setInventorySlotContents(i, stack.stackSize <= 0 ? null : stack);
				cookingLogic.setInput(input);
				return;
			}
		}
	}

	private void pullFuel() {
		if (cookingLogic.getFuel() != null) {
			return;
		}
		BackpackWrapper wrapper = getBackpackWrapper();
		for (int i = 0; i < wrapper.getSizeInventory(); i++) {
			ItemStack stack = wrapper.getStackInSlot(i);
			if (stack != null && TileEntityFurnace.getItemBurnTime(stack) > 0) {
				ItemStack fuel = stack.copy();
				fuel.stackSize = 1;
				stack.stackSize--;
				wrapper.setInventorySlotContents(i, stack.stackSize <= 0 ? null : stack);
				cookingLogic.setFuel(fuel);
				return;
			}
		}
	}

	private void pushOutput() {
		ItemStack output = cookingLogic.getOutput();
		if (output == null) {
			return;
		}
		ItemStack leftover = InventoryHelper.insertIntoBackpack(getBackpackWrapper(), output);
		if (leftover == null) {
			cookingLogic.setOutput(null);
		} else if (leftover.stackSize != output.stackSize) {
			cookingLogic.setOutput(leftover);
		}
	}
}
