package net.p3pp3rf1y.sophisticatedbackpacks.client.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;

/** Simple box model used to render a worn backpack on the player's back. */
public class ModelBackpack extends ModelBase {
	private final ModelRenderer backpack;

	public ModelBackpack() {
		textureWidth = 16;
		textureHeight = 16;
		backpack = new ModelRenderer(this, 0, 0);
		backpack.addBox(-4.0F, 0.0F, -1.0F, 8, 10, 3);
		backpack.setRotationPoint(0.0F, 0.0F, 0.0F);
	}

	@Override
	public void render(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scale) {
		backpack.render(scale);
	}
}
