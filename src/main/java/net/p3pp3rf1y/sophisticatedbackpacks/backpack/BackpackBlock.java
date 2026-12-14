package net.p3pp3rf1y.sophisticatedbackpacks.backpack;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;
import net.p3pp3rf1y.sophisticatedbackpacks.SophisticatedBackpacks;
import net.p3pp3rf1y.sophisticatedbackpacks.common.gui.GuiHandler;

public class BackpackBlock extends Block {
	private Item backpackItem;

	public BackpackBlock() {
		super(Material.cloth);
		setHardness(0.8F);
		setStepSound(soundTypeCloth);
		setHarvestLevel("shears", 0);
	}

	/** The item form of this block (the standalone BackpackItem registered under the same name). */
	public void setBackpackItem(Item item) {
		this.backpackItem = item;
	}

	@Override
	public ItemStack getPickBlock(MovingObjectPosition target, World world, int x, int y, int z) {
		if (backpackItem != null) {
			return new ItemStack(backpackItem);
		}
		return super.getPickBlock(target, world, x, y, z);
	}

	@Override
	public int getRenderType() {
		return -1; // rendered by BackpackTESR
	}

	@Override
	public boolean renderAsNormalBlock() {
		return false;
	}

	@Override
	public boolean isOpaqueCube() {
		return false;
	}

	@Override
	public boolean hasTileEntity(int metadata) {
		return true;
	}

	@Override
	public TileEntity createTileEntity(World world, int metadata) {
		return new BackpackTileEntity();
	}

	@Override
	public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX, float hitY, float hitZ) {
		if (world.isRemote) {
			return true;
		}
		if (player.isSneaking() && player.getHeldItem() == null) {
			TileEntity te = world.getTileEntity(x, y, z);
			if (te instanceof BackpackTileEntity) {
				ItemStack backpack = ((BackpackTileEntity) te).getBackpack();
				player.inventory.setInventorySlotContents(player.inventory.currentItem, backpack);
				world.setBlockToAir(x, y, z);
				return true;
			}
		}
		player.openGui(SophisticatedBackpacks.instance, GuiHandler.BACKPACK_GUI_ID, world, x, y, z);
		return true;
	}

	@Override
	public void breakBlock(World world, int x, int y, int z, Block block, int metadata) {
		TileEntity te = world.getTileEntity(x, y, z);
		if (te instanceof BackpackTileEntity && !world.isRemote) {
			ItemStack backpack = ((BackpackTileEntity) te).getBackpack();
			if (backpack != null) {
				float f = 0.7F;
				double dx = world.rand.nextFloat() * f + (1.0F - f) * 0.5D;
				double dy = world.rand.nextFloat() * f + (1.0F - f) * 0.5D;
				double dz = world.rand.nextFloat() * f + (1.0F - f) * 0.5D;
				EntityItem entityItem = new EntityItem(world, x + dx, y + dy, z + dz, backpack);
				entityItem.delayBeforeCanPickup = 10;
				world.spawnEntityInWorld(entityItem);
			}
		}
		super.breakBlock(world, x, y, z, block, metadata);
	}
}
