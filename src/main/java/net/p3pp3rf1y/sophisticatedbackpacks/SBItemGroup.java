package net.p3pp3rf1y.sophisticatedbackpacks;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.p3pp3rf1y.sophisticatedbackpacks.init.ModItems;

public class SBItemGroup extends CreativeTabs {
	public SBItemGroup() {
		super(SophisticatedBackpacks.MOD_ID);
	}

	@Override
	public Item getTabIconItem() {
		return ModItems.BACKPACK;
	}
}
