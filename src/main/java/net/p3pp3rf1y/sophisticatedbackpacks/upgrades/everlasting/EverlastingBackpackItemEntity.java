package net.p3pp3rf1y.sophisticatedbackpacks.upgrades.everlasting;

import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

/**
 * Item entity for backpacks with the Everlasting upgrade: does not despawn and cannot be destroyed
 * by void, fire or lava.
 */
public class EverlastingBackpackItemEntity extends EntityItem {
	public EverlastingBackpackItemEntity(World world) {
		super(world);
	}

	public EverlastingBackpackItemEntity(World world, double x, double y, double z, ItemStack stack) {
		super(world, x, y, z, stack);
	}

	@Override
	public void onUpdate() {
		if (this.posY < -64.0D) {
			this.setPosition(this.posX, 256.0D, this.posZ);
			this.motionX = 0.0D;
			this.motionY = 0.0D;
			this.motionZ = 0.0D;
			this.fallDistance = 0.0F;
		}
		super.onUpdate();
		this.age = 0; // never despawn
	}

	@Override
	public boolean attackEntityFrom(DamageSource source, float amount) {
		if (source == DamageSource.outOfWorld || source == DamageSource.inFire
				|| source == DamageSource.onFire || source == DamageSource.lava) {
			return false;
		}
		return super.attackEntityFrom(source, amount);
	}
}
