package me.aap.fermata.addon.stremio;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import org.junit.Test;

import java.io.IOException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class RequestCacheTest {
	@Test
	public void simultaneousRequestsShareOneLoadAndOtherUrlsCanFinish() throws Exception {
		RequestCache<String> cache = new RequestCache<>(2, 100, () -> 0L);
		AtomicInteger loads = new AtomicInteger();
		CountDownLatch started = new CountDownLatch(1);
		CountDownLatch release = new CountDownLatch(1);
		FutureTask<String> first = new FutureTask<>(() -> cache.get("a", () -> {
			loads.incrementAndGet();
			started.countDown();
			assertTrue(release.await(5, TimeUnit.SECONDS));
			return "first";
		}));
		new Thread(first).start();
		FutureTask<String> second = new FutureTask<>(() -> cache.get("a", () -> {
			loads.incrementAndGet();
			return "duplicate";
		}));
		Thread waiter = new Thread(second);
		try {
			assertTrue(started.await(5, TimeUnit.SECONDS));
			waiter.start();
			long end = System.nanoTime() + TimeUnit.SECONDS.toNanos(3);
			while (!second.isDone() && waiter.getState() != Thread.State.WAITING && System.nanoTime() < end)
				Thread.sleep(1);
			assertEquals(Thread.State.WAITING, waiter.getState());
			assertEquals("other", cache.get("b", () -> "other"));
		} finally {
			release.countDown();
		}
		assertEquals("first", first.get(5, TimeUnit.SECONDS));
		assertEquals("first", second.get(5, TimeUnit.SECONDS));
		assertEquals(1, loads.get());
	}

	@Test
	public void clearDuringLoadCannotOverwriteFreshData() throws Exception {
		RequestCache<String> cache = new RequestCache<>(2, 100, () -> 0L);
		assertEquals("old", cache.get("a", () -> {
			cache.clear();
			assertEquals("new", cache.get("a", () -> "new"));
			return "old";
		}));
		assertEquals("new", cache.get("a", () -> "unexpected"));
	}

	@Test
	public void failureCanBeRetriedImmediately() throws Exception {
		RequestCache<String> cache = new RequestCache<>(2, 100, () -> 0L);
		try {
			cache.get("a", () -> { throw new IOException("offline"); });
			fail();
		} catch (IOException ex) {
			assertEquals("offline", ex.getMessage());
		}
		assertEquals("recovered", cache.get("a", () -> "recovered"));
	}

	@Test
	public void expiresFromCompletionAndEvictsLeastRecentlyUsed() throws Exception {
		AtomicLong time = new AtomicLong();
		RequestCache<String> cache = new RequestCache<>(2, 100, time::get);
		cache.get("a", () -> {
			time.set(50);
			return "one";
		});
		cache.get("b", () -> "two");
		time.set(149);
		assertEquals("one", cache.get("a", () -> "unexpected"));
		cache.get("c", () -> "three");
		assertEquals("replacement", cache.get("b", () -> "replacement"));
		cache.clear();
		cache.get("d", () -> "old");
		time.addAndGet(100);
		assertEquals("new", cache.get("d", () -> "new"));
	}
}
