package me.aap.fermata.addon.stremio;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

import org.junit.Test;

import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicLong;

public class AddonDeadlineTest {
	@Test
	public void slowProvidersShareOneBudgetAndReadyResultsSurvive() throws Exception {
		AtomicLong clock = new AtomicLong();
		AddonDeadline deadline = new AddonDeadline(clock::get, 30);
		FutureTask<String> slow = new FutureTask<>(() -> "slow") {
			@Override
			public String get(long timeout, TimeUnit unit) throws TimeoutException {
				clock.addAndGet(unit.toNanos(timeout));
				throw new TimeoutException();
			}
		};
		FutureTask<String> ready = new FutureTask<>(() -> "ready");
		ready.run();
		clock.set(8);
		for (int i = 0; i < 4; i++) {
			try {
				deadline.await(slow);
				fail();
			} catch (TimeoutException expected) {
				assertEquals(30, clock.get());
			}
		}
		assertEquals("ready", deadline.await(ready));
	}
}
