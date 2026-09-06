package ch.braincell.javafx.svg;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import javafx.application.Platform;

/**
 * Starts the JavaFX toolkit once per JVM so tests can exercise nodes that need a
 * live toolkit (image loading, font metrics).
 */
public final class JavaFXTestToolkit {

	private static boolean started = false;

	private JavaFXTestToolkit() {
	}

	public static synchronized void init() {
		if (started) {
			return;
		}
		CountDownLatch latch = new CountDownLatch(1);
		try {
			Platform.startup(latch::countDown);
		} catch (IllegalStateException alreadyRunning) {
			latch.countDown();
		}
		try {
			if (!latch.await(10, TimeUnit.SECONDS)) {
				throw new IllegalStateException("JavaFX toolkit did not start within 10s");
			}
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
			throw new IllegalStateException("Interrupted while starting JavaFX toolkit", e);
		}
		started = true;
	}
}
