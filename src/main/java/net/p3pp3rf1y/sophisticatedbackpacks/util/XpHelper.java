package net.p3pp3rf1y.sophisticatedbackpacks.util;

import net.minecraft.entity.player.EntityPlayer;

/** Experience point / liquid-XP conversion helpers (20 mB per XP point). */
public final class XpHelper {
	public static final int MB_PER_XP = 20;

	private XpHelper() {
	}

	public static void addXp(EntityPlayer player, int points) {
		player.experienceTotal += points;
		recompute(player);
	}

	public static void removeXp(EntityPlayer player, int points) {
		player.experienceTotal = Math.max(0, player.experienceTotal - points);
		recompute(player);
	}

	private static void recompute(EntityPlayer player) {
		int total = player.experienceTotal;
		int level = 0;
		while (total >= xpForLevel(level)) {
			total -= xpForLevel(level);
			level++;
		}
		player.experienceLevel = level;
		player.experience = xpForLevel(level) == 0 ? 0.0F : (float) total / (float) xpForLevel(level);
	}

	/** XP needed to advance from {@code level} to {@code level + 1}. */
	private static int xpForLevel(int level) {
		if (level <= 15) {
			return 2 * level + 7;
		}
		if (level <= 30) {
			return 5 * level - 38;
		}
		return 9 * level - 158;
	}
}
