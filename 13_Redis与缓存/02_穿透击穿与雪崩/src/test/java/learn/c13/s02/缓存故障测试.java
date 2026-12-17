package learn.c13.s02;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

// 对照 缓存故障.java 的行为。
// 对照第 4 秒与第 5 秒的返回值，再检查并发读取同一个键时实际加载了几次。
class 缓存故障测试 {
    @Test
    void negativeResultExpiresSooner() {
        var cache = new 缓存故障();
        assertTrue(cache.get(1, 0, k -> null).isEmpty());
        assertTrue(cache.get(1, 4, k -> "new").isEmpty());
        assertEquals("new", cache.get(1, 5, k -> "new").orElseThrow());
    }

    @Test
    void coalescesLoadsForOneKey() throws Exception {
        var cache = new 缓存故障();
        var calls = new AtomicInteger();
        Callable<String> read = () -> cache.get(2, 0, k -> "v" + calls.incrementAndGet()).orElseThrow();
        var pool = Executors.newFixedThreadPool(4);
        try {
            for (var job : pool.invokeAll(java.util.Collections.nCopies(12, read), 3, TimeUnit.SECONDS)) {
                assertEquals("v1", job.get());
            }
            assertEquals(1, calls.get());
        } finally {
            pool.shutdownNow();
        }
    }

    @Test
    void positiveKeysExpireAtDifferentTimes() {
        var cache = new 缓存故障();
        for (int id : new int[]{0, 1}) cache.get(id, 0, k -> "old");
        assertEquals("new", cache.get(0, 60, k -> "new").orElseThrow());
        assertEquals("old", cache.get(1, 60, k -> "new").orElseThrow());
    }

    @Test
    void creationCanInvalidateNegativeResultEarly() {
        var cache = new 缓存故障();
        assertTrue(cache.get(9, 0, id -> null).isEmpty());
        cache.invalidate(9);
        assertEquals("Java", cache.get(9, 1, id -> "Java").orElseThrow());
    }
}
