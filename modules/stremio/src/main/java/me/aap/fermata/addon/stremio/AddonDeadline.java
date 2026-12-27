package me.aap.fermata.addon.stremio;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.function.LongSupplier;

/** One wait budget per parallel batch. Still collect ready results in add-on order after expiry. */
final class AddonDeadline {
	private final LongSupplier clock;
	private final long end;

	AddonDeadline() {
		this(System::nanoTime, TimeUnit.SECONDS.toNanos(30));
	}

	AddonDeadline(LongSupplier clock, long nanos) {
		this.clock = clock;
		end = clock.getAsLong() + nanos;
	}

	<T> T next(BlockingQueue<T> responses) throws InterruptedException {
		return responses.poll(Math.max(0, end - clock.getAsLong()), TimeUnit.NANOSECONDS);
	}

	<T> T await(Future<T> result) throws InterruptedException, ExecutionException, TimeoutException {
		long left = end - clock.getAsLong();
		if ((left <= 0) && !result.isDone()) throw new TimeoutException();
		return result.get(Math.max(0, left), TimeUnit.NANOSECONDS);
	}
}
