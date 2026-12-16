package net.p3pp3rf1y.sophisticatedbackpacks.client.render;

import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.IItemRenderer;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackItem;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.client.model.ModelBackpack;
import org.lwjgl.opengl.GL11;

/**
 * Renders the backpack item as the 3D backpack model (what 1.16 does via the block model's item
 * transform) in every item context: GUI slot, dropped item and held (first/third person) form.
 */
public class BackpackItemRenderer implements IItemRenderer {
	private static final ResourceLocation BACKPACK_TEXTURE =
			new ResourceLocation("sophisticatedbackpacks", "textures/entity/backpack.png");
	/** Model pixels -> block units (the model is authored in the 1.16 16px convention). */
	private static final float MODEL_SCALE = 0.0625F;
	/** Approximate backpack body height in block units (13 pixels), used to vertically center the model. */
	private static final float HALF_MODEL_HEIGHT = 6.5F / 16.0F;

	private final ModelBackpack model = new ModelBackpack();

	@Override
	public boolean handleRenderType(ItemStack item, ItemRenderType type) {
		return type == ItemRenderType.INVENTORY || type == ItemRenderType.ENTITY
				|| type == ItemRenderType.EQUIPPED || type == ItemRenderType.EQUIPPED_FIRST_PERSON;
	}

	@Override
	public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack item, ItemRendererHelper helper) {
		return helper == ItemRendererHelper.ENTITY_ROTATION
				|| helper == ItemRendererHelper.ENTITY_BOBBING
				|| helper == ItemRendererHelper.BLOCK_3D
				|| helper == ItemRendererHelper.EQUIPPED_BLOCK
				|| helper == ItemRendererHelper.INVENTORY_BLOCK;
	}

	@Override
	public void renderItem(ItemRenderType type, ItemStack item, Object... data) {
		if (item == null) {
			return;
		}
		BackpackWrapper wrapper = new BackpackWrapper(item);
		int tier = item.getItem() instanceof BackpackItem
				? ModelBackpack.getTierIndex(((BackpackItem) item.getItem()).getTierName()) : 0;
		Minecraft.getMinecraft().getTextureManager().bindTexture(BACKPACK_TEXTURE);
		GL11.glPushMatrix();

		if (type == ItemRenderType.ENTITY) {
			// dropped item: Forge has already translated to the entity, applied the spin and the 0.25 scale;
			// render the model centered on the origin.
			GL11.glTranslatef(-0.5F, -HALF_MODEL_HEIGHT, -0.5F);
			renderModelBlockSpace(wrapper, tier);
		} else if (type == ItemRenderType.EQUIPPED || type == ItemRenderType.EQUIPPED_FIRST_PERSON) {
			// held: renderEquippedItem already translated by (-0.5, -0.5, -0.5); center the model height so
			// the backpack sits centered in the hand instead of hanging below it.
			GL11.glTranslatef(0.0F, 0.5F - HALF_MODEL_HEIGHT, 0.0F);
			renderModelBlockSpace(wrapper, tier);
		} else {
			renderModelBlockSpace(wrapper, tier);
		}

		GL11.glPopMatrix();
		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
	}

	/** Renders the model in block-item space: base at y=0, centered in X/Z at 0.5 (matches the placed block TESR). */
	private void renderModelBlockSpace(BackpackWrapper wrapper, int tier) {
		GL11.glTranslatef(0.5F, 0.0F, 0.5F);
		GL11.glScalef(MODEL_SCALE, MODEL_SCALE, MODEL_SCALE);
		GL11.glTranslatef(0.0F, 24.0F, 0.0F);
		GL11.glRotatef(180.0F, 1.0F, 0.0F, 0.0F);
		model.renderModel(wrapper.getClothColor(), wrapper.getBorderColor(), tier, 1.0F);
	}
}
