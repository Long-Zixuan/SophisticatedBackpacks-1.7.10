package net.p3pp3rf1y.sophisticatedbackpacks.client.render;

import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackItem;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackTileEntity;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.client.model.ModelBackpack;
import org.lwjgl.opengl.GL11;

/** Renders the placed backpack block as the 1.16 backpack model (cloth/border tinted). */
public class BackpackTESR extends TileEntitySpecialRenderer {
	private static final ResourceLocation BACKPACK_TEXTURE =
			new ResourceLocation("sophisticatedbackpacks", "textures/entity/backpack.png");
	private final ModelBackpack model = new ModelBackpack();

	@Override
	public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float partialTick) {
		if (!(tile instanceof BackpackTileEntity)) {
			return;
		}
		ItemStack backpack = ((BackpackTileEntity) tile).getBackpack();
		if (backpack == null) {
			return;
		}
		BackpackWrapper wrapper = new BackpackWrapper(backpack);
		int clothColor = wrapper.getClothColor();
		int borderColor = wrapper.getBorderColor();
		int tier = backpack.getItem() instanceof BackpackItem
				? ModelBackpack.getTierIndex(((BackpackItem) backpack.getItem()).getTierName()) : 0;
		bindTexture(BACKPACK_TEXTURE);
		GL11.glPushMatrix();
		GL11.glTranslated(x + 0.5D, y, z + 0.5D);
		GL11.glScalef(0.0625F, 0.0625F, 0.0625F);
		// the model uses the 1.16 entity convention (pixels, y down, renderer origin at 0,24,0);
		// rotate 180 about X to stand it upright in the y-up TESR space, then lift so its bottom is at y=0
		GL11.glTranslatef(0.0F, 24.0F, 0.0F);
		GL11.glRotatef(180.0F, 1.0F, 0.0F, 0.0F);
		model.renderModel(clothColor, borderColor, tier, 1.0F);
		GL11.glPopMatrix();
		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
	}
}
