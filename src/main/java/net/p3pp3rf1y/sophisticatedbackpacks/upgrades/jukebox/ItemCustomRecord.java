package net.p3pp3rf1y.sophisticatedbackpacks.upgrades.jukebox;

import net.minecraft.item.ItemRecord;
import net.minecraft.util.ResourceLocation;
import net.p3pp3rf1y.sophisticatedbackpacks.SophisticatedBackpacks;

/**
 * Custom music disc. Uses the vanilla record code paths (jukebox insert / eject / aux SFX playback),
 * so "Now Playing" chat text and stopping on eject / block break work automatically. The only thing we
 * override is the sound resource location, pointing at the OGG shipped in
 * assets/sophisticatedbackpacks/sounds/records/.
 */
public class ItemCustomRecord extends ItemRecord {
	public ItemCustomRecord(String recordName) {
		super(recordName);
		setCreativeTab(SophisticatedBackpacks.tab);
	}

	@Override
	public ResourceLocation getRecordResource(String name) {
		return new ResourceLocation("sophisticatedbackpacks:records." + recordName);
	}
}
