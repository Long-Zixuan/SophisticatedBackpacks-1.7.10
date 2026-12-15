package net.p3pp3rf1y.sophisticatedbackpacks.api;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

/**
 * Upgrade wrappers that need to do work every tick. When the backpack is worn/held, {@code player} is the
 * carrier and {@code (x, y, z)} is the player's position; when the backpack is placed as a block, {@code player}
 * is {@code null} and {@code (x, y, z)} is the block's position. Player-bound upgrades must no-op when
 * {@code player == null}.
 */
public interface ITickableUpgrade {
	void tick(EntityPlayer player, World world, double x, double y, double z);
}
