package com.omnixys.test;

import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CacheTestUtilsTest {

    @Test
    void awaitCached_shouldReturnValueImmediately() throws InterruptedException {
        String value = CacheTestUtils.awaitCached(() -> Optional.of("cached"), Duration.ofSeconds(2));

        assertEquals("cached", value);
    }

    @Test
    void awaitCached_shouldRetryUntilValueAppears() throws InterruptedException {
        AtomicInteger attempts = new AtomicInteger();

        String value = CacheTestUtils.awaitCached(() -> {
            if (attempts.incrementAndGet() < 3) {
                return Optional.empty();
            }
            return Optional.of("eventually");
        }, Duration.ofSeconds(5));

        assertEquals("eventually", value);
        assertEquals(3, attempts.get());
    }

    @Test
    void awaitCached_shouldFailWhenValueNeverAppears() {
        assertThrows(AssertionError.class,
                () -> CacheTestUtils.awaitCached(Optional::empty, Duration.ofMillis(200)));
    }
}
