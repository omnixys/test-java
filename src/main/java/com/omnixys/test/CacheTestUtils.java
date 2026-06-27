package com.omnixys.test;

import java.time.Duration;
import java.util.Optional;

public final class CacheTestUtils {

    private CacheTestUtils() {}

    public static <T> T awaitCached(ValueSupplier<Optional<T>> supplier, Duration timeout) throws InterruptedException {
        long deadline = System.nanoTime() + timeout.toNanos();
        while (System.nanoTime() < deadline) {
            Optional<T> result = supplier.get();
            if (result.isPresent()) {
                return result.get();
            }
            Thread.sleep(50);
        }
        throw new AssertionError("Cache value not available within " + timeout);
    }

    @FunctionalInterface
    public interface ValueSupplier<T> {
        T get() throws InterruptedException;
    }
}
