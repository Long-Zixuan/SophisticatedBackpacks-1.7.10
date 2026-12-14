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

/** Renders a worn backpack on the player's back (tinted with its cloth color). */
public class BackpackLayer {
	private static final ResourceLocation BACKPACK_TEXTURE =
			new ResourceLocation("sophisticatedbackpacks", "textures/items/backpack_cloth.png");
	private final ModelBackpack model = new ModelBackpack();

	@SubscribeEvent
	public void onRenderPlayerSpecials(RenderPlayerEvent.Specials.Pre event) {
		EntityPlayer player = event.entityPlayer;
		ItemStack backpack = player.getCurrentArmor(2);
		if (backpack == null || !(backpack.getItem() instanceof BackpackItem)) {
			return;
		}
		int color = new BackpackWrapper(backpack).getClothColor();
		Minecraft.getMinecraft().getTextureManager().bindTexture(BACKPACK_TEXTURE);
		GL11.glPushMatrix();
		GL11.glColor3f(((color >> 16) & 255) / 255.0F, ((color >> 8) & 255) / 255.0F, (color & 255) / 255.0F);
		GL11.glTranslatef(0.0F, 0.0F, 0.125F);
		float bodyPitch = event.renderer.modelBipedMain.bipedBody.rotateAngleX;
		GL11.glRotatef(bodyPitch * (180.0F / (float) Math.PI), 1.0F, 0.0F, 0.0F);
		model.render(player, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0625F);
		GL11.glPopMatrix();
		GL11.glColor3f(1.0F, 1.0F, 1.0F);
	}
}
