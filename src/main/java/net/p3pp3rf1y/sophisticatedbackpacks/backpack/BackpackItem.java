package net.p3pp3rf1y.sophisticatedbackpacks.backpack;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.fluids.FluidTankInfo;
import net.p3pp3rf1y.sophisticatedbackpacks.SophisticatedBackpacks;
import net.p3pp3rf1y.sophisticatedbackpacks.api.IEnergyStorage;
import net.p3pp3rf1y.sophisticatedbackpacks.api.ITickableUpgrade;
import net.p3pp3rf1y.sophisticatedbackpacks.common.gui.GuiHandler;
import net.p3pp3rf1y.sophisticatedbackpacks.upgrades.UpgradeType;
import net.p3pp3rf1y.sophisticatedbackpacks.upgrades.UpgradeWrapperBase;
import net.p3pp3rf1y.sophisticatedbackpacks.upgrades.everlasting.EverlastingBackpackItemEntity;
import net.p3pp3rf1y.sophisticatedbackpacks.util.InventoryInteractionHelper;
import net.p3pp3rf1y.sophisticatedbackpacks.util.ItemBase;
import org.lwjgl.input.Keyboard;

import java.util.List;

public class BackpackItem extends ItemBase {
	public static final String BACKPACK_TOOLTIP = "item.sophisticatedbackpacks.backpack.tooltip.";
	private final int numberOfSlots;
	private final int numberOfUpgradeSlots;
	private final Block block;
	private final boolean fireResistant;
	private final String tierName;
	private IIcon clothIcon;
	private IIcon borderIcon;
	private IIcon clipsIcon;

	public BackpackItem(String tierName, int numberOfSlots, int numberOfUpgradeSlots, Block block) {
		this(tierName, numberOfSlots, numberOfUpgradeSlots, block, false);
	}

	public BackpackItem(String tierName, int numberOfSlots, int numberOfUpgradeSlots, Block block, boolean fireResistant) {
		this.tierName = tierName;
		this.numberOfSlots = numberOfSlots;
		this.numberOfUpgradeSlots = numberOfUpgradeSlots;
		this.block = block;
		this.fireResistant = fireResistant;
		if (block instanceof BackpackBlock) {
			((BackpackBlock) block).setBackpackItem(this);
		}
		setMaxStackSize(1);
	}

	public int getNumberOfSlots() {
		return numberOfSlots;
	}

	public int getNumberOfUpgradeSlots() {
		return numberOfUpgradeSlots;
	}

	public String getTierName() {
		return tierName;
	}

	public Block getBlock() {
		return block;
	}

	@Override
	public boolean requiresMultipleRenderPasses() {
		return true;
	}

	@Override
	public int getRenderPasses(int metadata) {
		return 3;
	}

	@Override
	public void registerIcons(IIconRegister iconRegister) {
		super.registerIcons(iconRegister);
		clothIcon = iconRegister.registerIcon("sophisticatedbackpacks:backpack_cloth");
		borderIcon = iconRegister.registerIcon("sophisticatedbackpacks:backpack_border");
		clipsIcon = iconRegister.registerIcon("sophisticatedbackpacks:" + tierName + "_clips");
	}

	@Override
	public IIcon getIcon(ItemStack stack, int pass) {
		if (pass == 0) {
			return clothIcon;
		}
		if (pass == 1) {
			return borderIcon;
		}
		return clipsIcon;
	}

	@Override
	public int getColorFromItemStack(ItemStack stack, int pass) {
		BackpackWrapper wrapper = new BackpackWrapper(stack);
		if (pass == 0) {
			return wrapper.getClothColor();
		}
		if (pass == 1) {
			return wrapper.getBorderColor();
		}
		return 0xFFFFFF;
	}

	@Override
	public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
		if (!world.isRemote) {
			// y = -1 marks "item in hand" context (x = inventory slot index)
			player.openGui(SophisticatedBackpacks.instance, GuiHandler.BACKPACK_GUI_ID, world, player.inventory.currentItem, -1, 0);
		}
		return stack;
	}

	@Override
	public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side, float hitX, float hitY, float hitZ) {
		if (!player.isSneaking()) {
			return false;
		}
		if (world.isRemote) {
			return true;
		}
		// Restock / deposit upgrades take priority over placing the backpack.
		if (InventoryInteractionHelper.tryInventoryInteraction(player, world, x, y, z)) {
			return true;
		}
		int px = x;
		int py = y;
		int pz = z;
		switch (side) {
			case 0:
				py--;
				break;
			case 1:
				py++;
				break;
			case 2:
				pz--;
				break;
			case 3:
				pz++;
				break;
			case 4:
				px--;
				break;
			case 5:
				px++;
				break;
			default:
				break;
		}
		if (world.isAirBlock(px, py, pz) || world.getBlock(px, py, pz).isReplaceable(world, px, py, pz)) {
			world.setBlock(px, py, pz, block);
			TileEntity te = world.getTileEntity(px, py, pz);
			if (te instanceof BackpackTileEntity) {
				((BackpackTileEntity) te).setBackpack(stack.copy());
				// send the tile entity description to clients so the backpack renders and the GUI can resolve it there too
				world.markBlockForUpdate(px, py, pz);
			}
			world.playSoundEffect(px + 0.5D, py + 0.5D, pz + 0.5D, block.stepSound.getBreakSound(),
					(block.stepSound.getVolume() + 1.0F) / 2.0F, block.stepSound.getPitch() * 0.8F);
			if (!player.capabilities.isCreativeMode) {
				stack.stackSize--;
			}
			return true;
		}
		return false;
	}

	@Override
	public boolean isValidArmor(ItemStack stack, int armorType, Entity entity) {
		return armorType == 1; // chest slot
	}

	@Override
	public void onUpdate(ItemStack stack, World world, Entity entity, int slot, boolean isCurrentItem) {
		if (!world.isRemote && entity instanceof EntityPlayer) {
			EntityPlayer player = (EntityPlayer) entity;
			BackpackWrapper wrapper = new BackpackWrapper(stack);
			for (UpgradeWrapperBase upgrade : wrapper.getUpgradeHandler().getWrappers()) {
				if (upgrade instanceof ITickableUpgrade && upgrade.isEnabled()) {
					((ITickableUpgrade) upgrade).tick(player, world, player.posX, player.posY, player.posZ);
				}
			}
		}
		super.onUpdate(stack, world, entity, slot, isCurrentItem);
	}

	@Override
	public boolean hasCustomEntity(ItemStack stack) {
		return new BackpackWrapper(stack).getUpgradeHandler().hasUpgrade(UpgradeType.EVERLASTING);
	}

	@Override
	public Entity createEntity(World world, Entity location, ItemStack itemstack) {
		if (location == null) {
			return null;
		}
		EverlastingBackpackItemEntity entity = new EverlastingBackpackItemEntity(world,
				location.posX, location.posY, location.posZ, itemstack);
		entity.delayBeforeCanPickup = 10;
		entity.motionX = location.motionX;
		entity.motionY = location.motionY;
		entity.motionZ = location.motionZ;
		return entity;
	}

	@Override
	@SuppressWarnings("unchecked")
	public void addInformation(ItemStack stack, EntityPlayer player, List tooltip, boolean advanced) {
		if (advanced) {
			tooltip.add("UUID: " + new BackpackWrapper(stack).getContentsUuid().toString());
		}
		BackpackWrapper wrapper = new BackpackWrapper(stack);
		for (FluidTankInfo info : wrapper.getFluidHandler().getTankInfo(ForgeDirection.UNKNOWN)) {
			if (info.fluid != null) {
				tooltip.add(info.fluid.amount + " mB " + info.fluid.getLocalizedName());
			}
		}
		IEnergyStorage energyStorage = wrapper.getEnergyStorage();
		if (energyStorage != null) {
			tooltip.add(energyStorage.getEnergyStored() + " FE / " + energyStorage.getMaxEnergyStored() + " FE");
		}
		// if (!Keyboard.isKeyDown(Keyboard.KEY_LSHIFT)) {
		// 	tooltip.add(net.minecraft.util.StatCollector.translateToLocal(BACKPACK_TOOLTIP + "press_for_contents")
		// 			.replace("%s", "\u00a7b" + net.minecraft.util.StatCollector.translateToLocal(BACKPACK_TOOLTIP + "shift") + "\u00a77"));
		// } //Temporarily delete this logic
	}
}
