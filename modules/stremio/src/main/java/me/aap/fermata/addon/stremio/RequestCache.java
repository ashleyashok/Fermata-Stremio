package me.aap.fermata.addon.stremio;

import java.io.IOException;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.FutureTask;
import java.util.function.LongSupplier;

/** Shares simultaneous add-on GETs and keeps successful responses for a limited time. */
final class RequestCache<T> {
	private record Entry<T>(T value, long time) {}

	private final Map<String, FutureTask<T>> pending = new HashMap<>();
	private final Map<String, Entry<T>> ready = new LinkedHashMap<>(64, 0.75f, true);
	private final int capacity;
	private final long ttl;
	private final LongSupplier clock;

	RequestCache(int capacity, long ttl, LongSupplier clock) {
		this.capacity = capacity;
		this.ttl = ttl;
		this.clock = clock;
	}

	T get(String url, Callable<T> load) throws IOException {
		FutureTask<T> task;
		boolean owner;
		synchronized (this) {
			Entry<T> e = ready.get(url);
			if (e != null) {
				if (clock.getAsLong() - e.time() < ttl) return e.value();
				ready.remove(url);
			}
			task = pending.get(url);
			owner = task == null;
			if (owner) {
				task = new FutureTask<>(load);
				pending.put(url, task);
			}
		}

		// Run on the requesting worker, outside the lock so unrelated URLs stay parallel.
		T value = null;
		try {
			if (owner) task.run();
			value = task.get();
			return value;
		} catch (InterruptedException ex) {
			Thread.currentThread().interrupt();
			throw new IOException("Interrupted waiting for add-on", ex);
		} catch (ExecutionException ex) {
			Throwable cause = ex.getCause();
			if (cause instanceof IOException io) throw io;
			if (cause instanceof Error error) throw error;
			throw new IOException("Invalid add-on response", cause);
		} finally {
			if (owner) finish(url, task, value);
		}
	}

	private synchronized void finish(String url, FutureTask<T> task, T value) {
		// A refresh or sign-out may have detached this request while it was running.
		if (pending.get(url) != task) return;
		pending.remove(url);
		if (value == null) return;
		ready.put(url, new Entry<>(value, clock.getAsLong()));
		if (ready.size() > capacity) ready.remove(ready.keySet().iterator().next());
	}

	synchronized void clear() {
		pending.clear();
		ready.clear();
	}
}
