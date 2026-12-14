package net.p3pp3rf1y.sophisticatedbackpacks.util;

import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

/**
 * Network handlers in FML 1.7.10 run on Netty threads. Touching containers / ItemStack NBT there
 * races with the server main thread and corrupts the NBT, so the handlers queue their work here and
 * the server tick handler drains it on the main thread.
 */
public final class MainThreadTasks {
	private static final Queue<Runnable> TASKS = new ConcurrentLinkedQueue<Runnable>();

	private MainThreadTasks() {
	}

	public static void runLater(Runnable task) {
		TASKS.add(task);
	}

	public static void drain() {
		Runnable task;
		while ((task = TASKS.poll()) != null) {
			try {
				task.run();
			} catch (Throwable t) {
				t.printStackTrace();
			}
		}
	}
}
