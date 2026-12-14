package net.p3pp3rf1y.sophisticatedbackpacks.init;

import net.p3pp3rf1y.sophisticatedbackpacks.compat.EtFuturumCompat;

/**
 * Central compatibility registration. In the 1.16.x mod this also wired Curios, JEI, Botania,
 * CraftingTweaks, Quark and InventorySorter; none of those have a meaningful 1.7.10 counterpart,
 * so this port only keeps the Et Futurum Requiem soft-dependency integration.
 */
public final class ModCompat {
	private ModCompat() {}

	public static void preInit() {
		// Reserved for any compat that must run before item registration.
	}

	public static void init() {
		// Et Futurum Requiem recipes are registered from ModRecipes.init() after items exist.
		// Presence of Et Futurum Requiem is checked lazily via EtFuturumCompat.isLoaded().
	}

	public static boolean isEtFuturumLoaded() {
		return EtFuturumCompat.isLoaded();
	}
}
