package net.p3pp3rf1y.sophisticatedbackpacks.api;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

/** Upgrade wrappers that need to do work every tick while worn. */
public interface ITickableUpgrade {
	void tick(EntityPlayer player, World world);
}
