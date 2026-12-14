package net.p3pp3rf1y.sophisticatedbackpacks.upgrades;

/**
 * Stack upgrade (tiers 1-4 multiply the backpack stack size by 2/4/8/16).
 */
public class StackUpgradeItem extends UpgradeItemBase {
	private final int stackSizeMultiplier;

	public StackUpgradeItem(UpgradeType type, int stackSizeMultiplier) {
		super(type);
		this.stackSizeMultiplier = stackSizeMultiplier;
	}

	public int getStackSizeMultiplier() {
		return stackSizeMultiplier;
	}
}
