package bg.sofia.uni.fmi.mjt.pipeline;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CacheTest {
    private Cache cache;

    @BeforeEach
    void setUp() {
        cache = new Cache();
    }

    @Test
    void testCacheAndGetValue() {
        String key = "testKey";
        String value = "testValue";

        cache.cacheValue(key, value);
        Object cachedValue = cache.getCachedValue(key);

        assertEquals(value, cachedValue);
    }

    @Test
    void testCacheValueWithNullKey(){
        assertThrows(IllegalArgumentException.class, () -> cache.cacheValue(null, "value"));
    }

    @Test
    void testCacheValueWithNullValue(){
        assertThrows(IllegalArgumentException.class, () -> cache.cacheValue("key", null));
    }

    @Test
    void testGetCachedValueWithNullKey() {
        assertThrows(IllegalArgumentException.class, () -> cache.getCachedValue(null));
    }

    @Test
    void testContainsKeyWithNullKey() {
        assertThrows(IllegalArgumentException.class, () -> cache.containsKey(null));
    }

    @Test
    void testContainsKey() {
        String key = "existingKey";
        String value = "someValue";

        cache.cacheValue(key, value);

        assertTrue(cache.containsKey(key));
        assertFalse(cache.containsKey("nonExistingKey"));
    }

    @Test
    void testClearCache() {
        String key = "keyToClear";
        String value = "valueToClear";
        cache.cacheValue(key, value);
        cache.clear();
        assertFalse(cache.containsKey(key));
    }

    @Test
    void testIsEmpty() {
        assertTrue(cache.isEmpty());
        cache.cacheValue("key", "value");
        assertFalse(cache.isEmpty());
    }
}