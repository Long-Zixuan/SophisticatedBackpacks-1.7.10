package net.p3pp3rf1y.sophisticatedbackpacks.upgrades.jukebox;

import net.minecraft.item.ItemRecord;
import net.p3pp3rf1y.sophisticatedbackpacks.SophisticatedBackpacks;

/**
 * Custom music disc. Uses the vanilla record code paths (jukebox insert / eject / aux SFX playback),
 * so the sound event is defined as minecraft:records.&lt;recordName&gt; in assets/minecraft/sounds.json
 * (shipped by this mod) - that way the jukebox stops the music when the disc is ejected or the block
 * is broken.
 */
public class ItemCustomRecord extends ItemRecord {
	public ItemCustomRecord(String recordName) {
		super(recordName);
		setCreativeTab(SophisticatedBackpacks.tab);
	}
}
