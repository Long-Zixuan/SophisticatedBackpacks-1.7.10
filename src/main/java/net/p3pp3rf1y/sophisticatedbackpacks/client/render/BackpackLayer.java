package net.p3pp3rf1y.sophisticatedbackpacks.client.render;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackItem;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.client.model.ModelBackpack;
import org.lwjgl.opengl.GL11;

/** Renders a worn backpack on the player's back (1.16 model, cloth/border tinted). */
public class BackpackLayer {
	private static final ResourceLocation BACKPACK_TEXTURE =
			new ResourceLocation("sophisticatedbackpacks", "textures/entity/backpack.png");
	private final ModelBackpack model = new ModelBackpack();

	@SubscribeEvent
	public void onRenderPlayerSpecials(RenderPlayerEvent.Specials.Pre event) {
		EntityPlayer player = event.entityPlayer;
		ItemStack backpack = player.getCurrentArmor(2);
		if (backpack == null || !(backpack.getItem() instanceof BackpackItem)) {
			return;
		}
		BackpackWrapper wrapper = new BackpackWrapper(backpack);
		int clothColor = wrapper.getClothColor();
		int borderColor = wrapper.getBorderColor();
		int tier = backpack.getItem() instanceof BackpackItem
				? ModelBackpack.getTierIndex(((BackpackItem) backpack.getItem()).getTierName()) : 0;
		Minecraft.getMinecraft().getTextureManager().bindTexture(BACKPACK_TEXTURE);
		GL11.glPushMatrix();
		// The 1.7.10 living render context applies the same glScalef(-1,-1,1) and
		// glTranslatef(0,-1.501,0) that 1.16 does, so the 1.16 layer transform applies directly.
		if (player.isSneaking()) {
			GL11.glTranslatef(0.0F, 0.2F, 0.0F);
			GL11.glRotatef(90.0F / (float) Math.PI, 1.0F, 0.0F, 0.0F);
		}
		GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
		GL11.glTranslatef(0.0F, -0.75F, -0.3F);
		model.renderModel(clothColor, borderColor, tier, 0.0625F);
		GL11.glPopMatrix();
		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
	}
}
