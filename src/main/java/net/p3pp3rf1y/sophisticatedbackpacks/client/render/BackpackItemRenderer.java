package net.p3pp3rf1y.sophisticatedbackpacks.client.render;

import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.IItemRenderer;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.client.model.ModelBackpack;
import org.lwjgl.opengl.GL11;

/**
 * Renders the backpack item as the 3D backpack model (what 1.16 does via the block model's item
 * transform) instead of flat 2D layers.
 */
public class BackpackItemRenderer implements IItemRenderer {
	private static final ResourceLocation BACKPACK_TEXTURE =
			new ResourceLocation("sophisticatedbackpacks", "textures/entity/backpack.png");
	private final ModelBackpack model = new ModelBackpack();

	@Override
	public boolean handleRenderType(ItemStack item, ItemRenderType type) {
		return type == ItemRenderType.INVENTORY;
	}

	@Override
	public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack item, ItemRendererHelper helper) {
		return helper == ItemRendererHelper.INVENTORY_BLOCK;
	}

	@Override
	public void renderItem(ItemRenderType type, ItemStack item, Object... data) {
		if (type != ItemRenderType.INVENTORY || item == null) {
			return;
		}
		BackpackWrapper wrapper = new BackpackWrapper(item);
		Minecraft.getMinecraft().getTextureManager().bindTexture(BACKPACK_TEXTURE);
		GL11.glPushMatrix();
		// the model is a 1-block-tall object in the 1.16 entity convention (pixels, y down, origin 0,24,0)
		GL11.glTranslatef(0.5F, 0.0F, 0.5F);
		GL11.glScalef(0.0625F, 0.0625F, 0.0625F);
		GL11.glTranslatef(0.0F, 24.0F, 0.0F);
		GL11.glRotatef(180.0F, 1.0F, 0.0F, 0.0F);
		model.renderModel(wrapper.getClothColor(), wrapper.getBorderColor(), 1.0F);
		GL11.glPopMatrix();
		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
	}
}
