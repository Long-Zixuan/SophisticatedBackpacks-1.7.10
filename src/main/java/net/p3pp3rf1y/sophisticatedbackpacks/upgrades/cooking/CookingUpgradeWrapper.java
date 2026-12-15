package net.p3pp3rf1y.sophisticatedbackpacks.upgrades.cooking;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import net.p3pp3rf1y.sophisticatedbackpacks.api.ITickableUpgrade;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.upgrades.UpgradeType;
import net.p3pp3rf1y.sophisticatedbackpacks.upgrades.UpgradeWrapperBase;

/** Manual smelting/smoking/blasting upgrade. Items are placed in its GUI tab; this just ticks. */
public class CookingUpgradeWrapper extends UpgradeWrapperBase implements ITickableUpgrade {
	private final CookingLogic cookingLogic;

	public CookingUpgradeWrapper(BackpackWrapper backpackWrapper, int upgradeSlot, UpgradeType type, CookingLogic.RecipeType recipeType) {
		super(backpackWrapper, upgradeSlot, type);
		this.cookingLogic = new CookingLogic(backpackWrapper, upgradeSlot, recipeType);
	}

	public CookingLogic getCookingLogic() {
		return cookingLogic;
	}

	@Override
	public void tick(EntityPlayer player, World world, double x, double y, double z) {
		cookingLogic.tick();
	}
}
