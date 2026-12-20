package net.p3pp3rf1y.sophisticatedbackpacks.client.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import org.lwjgl.opengl.GL11;

/**
 * Port of the 1.16 {@code BackpackModel} (cloth / border / pouches / straps / clips), authored in the
 * same model coordinates (pixels, y up, renderer origin at 0,24,0) and using the 64x64 entity texture
 * {@code textures/entity/backpack.png}. Cloth and border parts are tinted per backpack; the clips
 * (buckles) use a per-tier row of that texture so each material looks different.
 */
public class ModelBackpack extends ModelBase {
	private final ModelRenderer cloth;
	private final ModelRenderer border;
	private final ModelRenderer frontPouch;
	private final ModelRenderer frontPouchBorder;
	private final ModelRenderer leftPouches;
	private final ModelRenderer leftPouchesBorder;
	private final ModelRenderer rightPouches;
	private final ModelRenderer rightPouchesBorder;
	private final ModelRenderer fabric;
	private final ModelRenderer fabricFront;
	private final ModelRenderer fabricLeft;
	private final ModelRenderer fabricRight;

	private final ModelRenderer[] clipsBody = new ModelRenderer[6];
	private final ModelRenderer[] clipsLeftPouches = new ModelRenderer[6];
	private final ModelRenderer[] clipsRightPouches = new ModelRenderer[6];
	private final ModelRenderer[] clipsFrontPouch = new ModelRenderer[6];

	public ModelBackpack() {
		textureWidth = 64;
		textureHeight = 64;

		cloth = new ModelRenderer(this);
		cloth.setRotationPoint(0.0F, 24.0F, 0.0F);
		cloth.setTextureOffset(0, 0);
		cloth.addBox(-3.5F, -13.25F, -3.25F, 7, 4, 6);
		cloth.setTextureOffset(0, 10);
		cloth.addBox(-5.0F, -13.0F, -3.0F, 10, 13, 6);

		border = new ModelRenderer(this);
		border.setRotationPoint(0.0F, 24.0F, 0.0F);
		border.setTextureOffset(44, 7);
		border.addBox(-3.5F, -9.25F, -3.25F, 7, 1, 1);
		border.setTextureOffset(50, 20);
		border.addBox(3.5F, -13.25F, -3.25F, 1, 5, 6);
		border.setTextureOffset(50, 9);
		border.addBox(-4.5F, -13.25F, -3.25F, 1, 5, 6);

		frontPouch = new ModelRenderer(this);
		frontPouch.setRotationPoint(0.0F, 24.0F, 0.0F);
		frontPouch.setTextureOffset(25, 0);
		frontPouch.addBox(-4.0F, -1.0F, -5.0F, 8, 1, 2);
		frontPouch.setTextureOffset(13, 2);
		frontPouch.addBox(-4.0F, -4.0F, -5.0F, 8, 2, 2);
		frontPouch.setTextureOffset(13, 0);
		frontPouch.addBox(-4.0F, -6.0F, -5.0F, 8, 1, 2);

		frontPouchBorder = new ModelRenderer(this);
		frontPouchBorder.setRotationPoint(0.0F, 24.0F, 0.0F);
		frontPouchBorder.setTextureOffset(44, 0);
		frontPouchBorder.addBox(-4.0F, -2.0F, -5.0F, 8, 1, 2);

		leftPouches = new ModelRenderer(this);
		leftPouches.setRotationPoint(0.0F, 24.0F, 0.0F);
		leftPouches.mirror = true;
		leftPouches.setTextureOffset(32, 5);
		leftPouches.addBox(-7.0F, -1.0F, -2.5F, 2, 1, 5);
		leftPouches.setTextureOffset(32, 13);
		leftPouches.addBox(-7.0F, -4.0F, -2.5F, 2, 2, 5);
		leftPouches.setTextureOffset(32, 11);
		leftPouches.addBox(-7.0F, -6.0F, -2.5F, 2, 1, 5);
		leftPouches.setTextureOffset(32, 22);
		leftPouches.addBox(-6.0F, -9.0F, -2.5F, 1, 2, 5);
		leftPouches.setTextureOffset(32, 20);
		leftPouches.addBox(-6.0F, -11.0F, -2.5F, 1, 1, 5);
		leftPouches.mirror = false;

		leftPouchesBorder = new ModelRenderer(this);
		leftPouchesBorder.setRotationPoint(0.0F, 24.0F, 0.0F);
		leftPouchesBorder.setTextureOffset(44, 0);
		leftPouchesBorder.addBox(-7.0F, -2.0F, -2.5F, 2, 1, 5);

		rightPouches = new ModelRenderer(this);
		rightPouches.setRotationPoint(0.0F, 24.0F, 0.0F);
		rightPouches.mirror = true;
		rightPouches.setTextureOffset(32, 5);
		rightPouches.addBox(5.0F, -1.0F, -2.5F, 2, 1, 5);
		rightPouches.setTextureOffset(32, 13);
		rightPouches.addBox(5.0F, -4.0F, -2.5F, 2, 2, 5);
		rightPouches.setTextureOffset(32, 11);
		rightPouches.addBox(5.0F, -6.0F, -2.5F, 2, 1, 5);
		rightPouches.setTextureOffset(32, 22);
		rightPouches.addBox(5.0F, -9.0F, -2.5F, 1, 2, 5);
		rightPouches.setTextureOffset(32, 20);
		rightPouches.addBox(5.0F, -11.0F, -2.5F, 1, 1, 5);
		rightPouches.mirror = false;

		rightPouchesBorder = new ModelRenderer(this);
		rightPouchesBorder.setRotationPoint(0.0F, 24.0F, 0.0F);
		rightPouchesBorder.mirror = true;
		rightPouchesBorder.setTextureOffset(44, 0);
		rightPouchesBorder.addBox(5.0F, -2.0F, -2.5F, 2, 1, 5);
		rightPouchesBorder.mirror = false;

		fabricFront = new ModelRenderer(this);
		fabricFront.setRotationPoint(-3.25F, 16.0F, -6.0F);
		fabricFront.setTextureOffset(0, 58);
		fabricFront.mirror = true;
		fabricFront.addBox(-0.75F, 3.0F, 1.0F, 8, 1, 2);
		fabricFront.mirror = false;

		fabricRight = new ModelRenderer(this);
		fabricRight.setRotationPoint(-3.25F, 16.0F, -6.0F);
		fabricRight.mirror = true;
		fabricRight.setTextureOffset(32, 52);
		fabricRight.addBox(8.25F, -2.0F, 3.5F, 1, 1, 5);
		fabricRight.setTextureOffset(8, 48);
		fabricRight.addBox(8.25F, 3.0F, 3.5F, 2, 1, 5);
		fabricRight.mirror = false;

		fabricLeft = new ModelRenderer(this);
		fabricLeft.setRotationPoint(-3.25F, 16.0F, -6.0F);
		fabricLeft.setTextureOffset(32, 52);
		fabricLeft.addBox(-2.75F, -2.0F, 3.5F, 1, 1, 5);
		fabricLeft.setTextureOffset(8, 48);
		fabricLeft.addBox(-3.75F, 3.0F, 3.5F, 2, 1, 5);

		fabric = new ModelRenderer(this);
		fabric.setRotationPoint(-3.25F, 16.0F, -6.0F);
		fabric.setTextureOffset(54, 0);
		fabric.addBox(1.25F, -4.75F, 5.75F, 1, 1, 1);
		fabric.setTextureOffset(58, 0);
		fabric.addBox(4.25F, -4.75F, 5.75F, 1, 1, 1);
		fabric.mirror = true;
		fabric.setTextureOffset(44, 0);
		fabric.addBox(1.25F, -5.75F, 5.75F, 4, 1, 1);
		fabric.mirror = false;
		fabric.setTextureOffset(16, 47);
		fabric.addBox(0.0F, -5.5F, 2.5F, 1, 4, 7);
		fabric.setTextureOffset(0, 47);
		fabric.addBox(5.5F, -5.5F, 2.5F, 1, 4, 7);

		// per-tier clips (buckles): each tier occupies a 3px band of the entity texture
		for (int tier = 0; tier < 6; tier++) {
			int y = 29 + tier * 3;
			clipsBody[tier] = bodyClips(y);
			clipsLeftPouches[tier] = leftPouchesClips(y);
			clipsRightPouches[tier] = rightPouchesClips(y);
			clipsFrontPouch[tier] = frontPouchClips(y);
		}
	}

	private ModelRenderer bodyClips(int y) {
		ModelRenderer m = new ModelRenderer(this);
		m.setRotationPoint(0.0F, 24.0F, 0.0F);
		m.setTextureOffset(22, y);
		m.addBox(-3.25F, -9.5F, -3.5F, 1, 2, 1);
		m.setTextureOffset(25, y);
		m.addBox(2.25F, -9.5F, -3.5F, 1, 2, 1);
		return m;
	}

	private ModelRenderer leftPouchesClips(int y) {
		ModelRenderer m = new ModelRenderer(this);
		m.setRotationPoint(0.0F, 24.0F, 0.0F);
		m.setTextureOffset(18, y);
		m.addBox(-6.25F, -10.0F, -0.5F, 1, 2, 1);
		m.setTextureOffset(6, y);
		m.addBox(-7.25F, -5.0F, -0.5F, 1, 2, 1);
		return m;
	}

	private ModelRenderer rightPouchesClips(int y) {
		ModelRenderer m = new ModelRenderer(this);
		m.setRotationPoint(0.0F, 24.0F, 0.0F);
		m.mirror = true;
		m.setTextureOffset(6, y);
		m.addBox(6.25F, -5.0F, -0.5F, 1, 2, 1);
		m.setTextureOffset(18, y);
		m.addBox(5.25F, -10.0F, -0.5F, 1, 2, 1);
		m.mirror = false;
		return m;
	}

	private ModelRenderer frontPouchClips(int y) {
		ModelRenderer m = new ModelRenderer(this);
		m.setRotationPoint(0.0F, 24.0F, 0.0F);
		m.setTextureOffset(0, y);
		m.addBox(2.0F, -5.0F, -5.25F, 1, 2, 1);
		m.setTextureOffset(3, y);
		m.addBox(-3.0F, -5.0F, -5.25F, 1, 2, 1);
		return m;
	}

	public static int getTierIndex(String tierName) {
		if ("copper".equals(tierName)) {
			return 1;
		}
		if ("iron".equals(tierName)) {
			return 2;
		}
		if ("gold".equals(tierName)) {
			return 3;
		}
		if ("diamond".equals(tierName)) {
			return 4;
		}
		if ("netherite".equals(tierName)) {
			return 5;
		}
		return 0;
	}

	public void renderModel(int clothColor, int borderColor, float scale) {
		renderModel(clothColor, borderColor, 0, scale);
	}

	public void renderModel(int clothColor, int borderColor, int tier, float scale) {
		float clothRed = ((clothColor >> 16) & 255) / 255.0F;
		float clothGreen = ((clothColor >> 8) & 255) / 255.0F;
		float clothBlue = (clothColor & 255) / 255.0F;
		float borderRed = ((borderColor >> 16) & 255) / 255.0F;
		float borderGreen = ((borderColor >> 8) & 255) / 255.0F;
		float borderBlue = (borderColor & 255) / 255.0F;

		if (tier < 0 || tier > 5) {
			tier = 0;
		}

		// straps and clips (buckles) are untinted
		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
		fabricLeft.render(scale);
		clipsLeftPouches[tier].render(scale);
		fabricRight.render(scale);
		clipsRightPouches[tier].render(scale);
		fabricFront.render(scale);
		clipsFrontPouch[tier].render(scale);
		fabric.render(scale);
		clipsBody[tier].render(scale);

		// pouches are cloth colored, their trims use the border color
		GL11.glColor4f(clothRed, clothGreen, clothBlue, 1.0F);
		leftPouches.render(scale);
		rightPouches.render(scale);
		frontPouch.render(scale);
		GL11.glColor4f(borderRed, borderGreen, borderBlue, 1.0F);
		leftPouchesBorder.render(scale);
		rightPouchesBorder.render(scale);
		frontPouchBorder.render(scale);

		GL11.glColor4f(clothRed, clothGreen, clothBlue, 1.0F);
		cloth.render(scale);
		GL11.glColor4f(borderRed, borderGreen, borderBlue, 1.0F);
		border.render(scale);
		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
	}

	@Override
	public void render(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw,
			float headPitch, float scale) {
		renderModel(0xFFFFFF, 0xFFFFFF, scale);
	}
}
