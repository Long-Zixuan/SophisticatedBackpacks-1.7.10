package net.p3pp3rf1y.sophisticatedbackpacks.common;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import net.p3pp3rf1y.sophisticatedbackpacks.util.MainThreadTasks;

/** Runs queued network work on the server main thread. */
public class ServerTickHandler {
	@SubscribeEvent
	public void onServerTick(TickEvent.ServerTickEvent event) {
		if (event.phase == TickEvent.Phase.END) {
			MainThreadTasks.drain();
		}
	}
}
