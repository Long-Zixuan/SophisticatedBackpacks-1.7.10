package net.p3pp3rf1y.sophisticatedbackpacks.init;

import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;

/** Mod fluids: liquid experience, used by the XP pump upgrade. */
public final class ModFluids {
	public static Fluid XP;

	private ModFluids() {}

	public static void init() {
		XP = new Fluid("sophisticatedbackpacks.xp").setUnlocalizedName("fluid.sophisticatedbackpacks.xp");
		FluidRegistry.registerFluid(XP);
	}
}
