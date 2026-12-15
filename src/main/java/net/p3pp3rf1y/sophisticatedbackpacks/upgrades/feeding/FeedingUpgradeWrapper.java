package net.p3pp3rf1y.sophisticatedbackpacks.upgrades.feeding;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.p3pp3rf1y.sophisticatedbackpacks.api.ITickableUpgrade;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.upgrades.FilteredUpgradeWrapperBase;
import net.p3pp3rf1y.sophisticatedbackpacks.upgrades.UpgradeType;

public class FeedingUpgradeWrapper extends FilteredUpgradeWrapperBase implements ITickableUpgrade {
	private int cooldown;

	public FeedingUpgradeWrapper(BackpackWrapper backpackWrapper, int upgradeSlot, UpgradeType type, int filterSlotCount) {
		super(backpackWrapper, upgradeSlot, type, filterSlotCount);
	}

	@Override
	public void tick(EntityPlayer player, World world, double x, double y, double z) {
		if (player == null) {
			return;
		}
		if (cooldown > 0) {
			cooldown--;
			return;
		}
		cooldown = 20;

		if (!player.getFoodStats().needFood()) {
			return;
		}

		BackpackWrapper wrapper = getBackpackWrapper();
		for (int i = 0; i < wrapper.getSizeInventory(); i++) {
			ItemStack stack = wrapper.getStackInSlot(i);
			if (stack != null && stack.getItem() instanceof ItemFood && getFilterLogic().matchesFilter(stack)) {
				ItemFood food = (ItemFood) stack.getItem();
				player.getFoodStats().addStats(food.func_150905_g(stack), food.func_150906_h(stack));
				wrapper.decrStackSize(i, 1);
				player.playSound("random.burp", 0.5F, player.worldObj.rand.nextFloat() * 0.1F + 0.9F);
				return;
			}
		}
	}
}
