package net.p3pp3rf1y.sophisticatedbackpacks.backpack;

import net.minecraft.dispenser.BehaviorDefaultDispenseItem;
import net.minecraft.dispenser.IBlockSource;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

/** Places a backpack block when a backpack is dispensed from a dispenser. */
public class BackpackDispenseBehavior extends BehaviorDefaultDispenseItem {
	@Override
	protected ItemStack dispenseStack(IBlockSource source, ItemStack stack) {
		ForgeDirection direction = ForgeDirection.getOrientation(source.getBlockMetadata() & 7);
		int x = source.getXInt() + direction.offsetX;
		int y = source.getYInt() + direction.offsetY;
		int z = source.getZInt() + direction.offsetZ;
		World world = source.getWorld();
		if (world.isAirBlock(x, y, z) && stack.getItem() instanceof BackpackItem) {
			BackpackItem backpackItem = (BackpackItem) stack.getItem();
			world.setBlock(x, y, z, backpackItem.getBlock());
			TileEntity tile = world.getTileEntity(x, y, z);
			if (tile instanceof BackpackTileEntity) {
				((BackpackTileEntity) tile).setBackpack(stack.copy());
			}
			stack.stackSize--;
			return stack;
		}
		return stack;
	}
}
