package net.p3pp3rf1y.sophisticatedbackpacks.client.render;

import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackTileEntity;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.client.model.ModelBackpack;
import org.lwjgl.opengl.GL11;

/** Renders the placed backpack block as a tinted backpack model. */
public class BackpackTESR extends TileEntitySpecialRenderer {
	private static final ResourceLocation CLOTH_TEXTURE =
			new ResourceLocation("sophisticatedbackpacks", "textures/items/backpack_cloth.png");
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
		int color = new BackpackWrapper(backpack).getClothColor();
		bindTexture(CLOTH_TEXTURE);
		GL11.glPushMatrix();
		GL11.glTranslated(x + 0.5D, y + 1.5D, z + 0.5D);
		GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
		GL11.glColor3f(((color >> 16) & 255) / 255.0F, ((color >> 8) & 255) / 255.0F, (color & 255) / 255.0F);
		model.render(null, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0625F);
		GL11.glPopMatrix();
		GL11.glColor3f(1.0F, 1.0F, 1.0F);
	}
}
