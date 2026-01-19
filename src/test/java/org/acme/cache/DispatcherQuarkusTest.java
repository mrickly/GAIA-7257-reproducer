package org.acme.cache;

import io.quarkus.cache.Cache;
import io.quarkus.cache.CacheManager;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeoutException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

@QuarkusTest
public class DispatcherQuarkusTest {

    @Inject
    DispatcherService dispatcherService;

    @Inject
    CacheManager cacheManager;

    void clearCache() {
        Optional<Cache> cache = cacheManager.getCache("test-cache");
        cache.ifPresent(value -> value.invalidateAll().await().indefinitely());
    }

    @Test
    public void testLookupWithoutCdi() throws ExecutionException, InterruptedException, TimeoutException {
        String value = dispatcherService.lookupWithoutCdi().get();
        assertEquals("expected", value);
    }

    @Test
    public void testLookupFromCacheWithoutCdi() throws ExecutionException, InterruptedException, TimeoutException {
        clearCache();
        String value = dispatcherService.lookupFromCacheWithoutCdi().get();
        clearCache();
        assertNull(value);
    }

    @Test
    public void testLookupWithCdi() throws ExecutionException, InterruptedException, TimeoutException {
        String value = dispatcherService.lookupWithCdi().get();
        assertEquals("expected", value);
    }

    @Test
    public void testLookupFromCacheWithCdi() throws ExecutionException, InterruptedException, TimeoutException {
        clearCache();
        String value = dispatcherService.lookupFromCacheWithCdi().get();
        clearCache();
        assertEquals("expected", value);
    }

}
