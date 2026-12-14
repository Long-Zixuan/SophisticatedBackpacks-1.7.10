package net.p3pp3rf1y.sophisticatedbackpacks.upgrades.cooking;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntityFurnace;
import net.p3pp3rf1y.sophisticatedbackpacks.Config;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackWrapper;

/**
 * Server-side cooking state machine shared by the manual and auto cooking upgrades. Input, fuel and
 * output items plus progress are persisted in the backpack's upgrade-slot settings NBT.
 */
public class CookingLogic {
	public enum RecipeType { SMELTING, SMOKING, BLASTING }

	private static final int BASE_COOK_TIME = 200;

	private final BackpackWrapper backpackWrapper;
	private final int upgradeSlot;
	private final RecipeType recipeType;

	public CookingLogic(BackpackWrapper backpackWrapper, int upgradeSlot, RecipeType recipeType) {
		this.backpackWrapper = backpackWrapper;
		this.upgradeSlot = upgradeSlot;
		this.recipeType = recipeType;
	}

	public RecipeType getRecipeType() {
		return recipeType;
	}

	private NBTTagCompound getNbt() {
		return backpackWrapper.getUpgradeSettingsForSlot(upgradeSlot);
	}

	public ItemStack getInput() {
		return getStack("input");
	}

	public void setInput(ItemStack stack) {
		setStack("input", stack);
	}

	public ItemStack getFuel() {
		return getStack("fuel");
	}

	public void setFuel(ItemStack stack) {
		setStack("fuel", stack);
	}

	public ItemStack getOutput() {
		return getStack("output");
	}

	public void setOutput(ItemStack stack) {
		setStack("output", stack);
	}

	public int getCookTime() {
		return getNbt().getInteger("cookTime");
	}

	public void setCookTime(int cookTime) {
		getNbt().setInteger("cookTime", cookTime);
	}

	public int getBurnTime() {
		return getNbt().getInteger("burnTime");
	}

	public void setBurnTime(int burnTime) {
		getNbt().setInteger("burnTime", burnTime);
	}

	public int getCookTimeTotal() {
		return Math.max(1, (int) Math.round(BASE_COOK_TIME / getSpeedMultiplier()));
	}

	public ItemStack getRecipeResult(ItemStack input) {
		if (input == null) {
			return null;
		}
		switch (recipeType) {
			case SMOKING:
				return CookingRecipes.getSmokingResult(input);
			case BLASTING:
				return CookingRecipes.getBlastingResult(input);
			default:
				return CookingRecipes.getSmeltingResult(input);
		}
	}

	private double getSpeedMultiplier() {
		switch (recipeType) {
			case SMOKING:
				return Config.COMMON.smokingUpgrade.cookingSpeedMultiplier;
			case BLASTING:
				return Config.COMMON.blastingUpgrade.cookingSpeedMultiplier;
			default:
				return Config.COMMON.smeltingUpgrade.cookingSpeedMultiplier;
		}
	}

	private double getFuelEfficiencyMultiplier() {
		switch (recipeType) {
			case SMOKING:
				return Config.COMMON.smokingUpgrade.fuelEfficiencyMultiplier;
			case BLASTING:
				return Config.COMMON.blastingUpgrade.fuelEfficiencyMultiplier;
			default:
				return Config.COMMON.smeltingUpgrade.fuelEfficiencyMultiplier;
		}
	}

	public boolean canSmelt(ItemStack input, ItemStack output) {
		if (input == null) {
			return false;
		}
		ItemStack result = getRecipeResult(input);
		if (result == null) {
			return false;
		}
		if (output == null) {
			return true;
		}
		return output.isItemEqual(result) && output.stackSize < Math.min(output.getMaxStackSize(), 64);
	}

	public void tick() {
		ItemStack input = getInput();
		ItemStack output = getOutput();

		if (input == null || !canSmelt(input, output)) {
			if (getCookTime() != 0) {
				setCookTime(0);
			}
			return;
		}

		int burnTime = getBurnTime();
		if (burnTime <= 0) {
			ItemStack fuel = getFuel();
			if (fuel == null) {
				setCookTime(0);
				return;
			}
			int fuelBurn = TileEntityFurnace.getItemBurnTime(fuel);
			if (fuelBurn <= 0) {
				setCookTime(0);
				return;
			}
			fuelBurn = Math.max(1, (int) Math.round(fuelBurn * getFuelEfficiencyMultiplier()));
			fuel.stackSize--;
			setFuel(fuel.stackSize <= 0 ? null : fuel);
			burnTime = fuelBurn;
		}
		setBurnTime(burnTime - 1);

		int cookTime = getCookTime() + 1;
		if (cookTime >= getCookTimeTotal()) {
			cookTime = 0;
			ItemStack result = getRecipeResult(input);
			if (output == null) {
				output = result.copy();
			} else {
				output = output.copy();
				output.stackSize++;
			}
			setOutput(output);
			input.stackSize--;
			setInput(input.stackSize <= 0 ? null : input);
		}
		setCookTime(cookTime);
	}

	private ItemStack getStack(String key) {
		NBTTagCompound nbt = getNbt();
		if (!nbt.hasKey(key)) {
			return null;
		}
		return ItemStack.loadItemStackFromNBT(nbt.getCompoundTag(key));
	}

	private void setStack(String key, ItemStack stack) {
		NBTTagCompound nbt = getNbt();
		if (stack == null) {
			nbt.removeTag(key);
		} else {
			NBTTagCompound tag = new NBTTagCompound();
			stack.writeToNBT(tag);
			nbt.setTag(key, tag);
		}
	}
}
