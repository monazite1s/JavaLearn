package learn.c13.s01;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

// 对照 缓存命中.java 的行为。
// 比较同一键、不同键与同对象内部调用三种情况，核对实际执行次数及失效后的下一次读取。
class 缓存命中测试 {
    @Test
    void readsAgainOnlyAfterEviction() throws Exception {
        assertEquals(new 缓存命中.Reads("42@1", "42@1", "42@2"), 缓存命中.run(42, 42));
    }

    @Test
    void twoKeysDoNotShareAValue() throws Exception {
        assertEquals(new 缓存命中.Reads("1@1", "2@2", "1@3"), 缓存命中.run(1, 2));
    }

    @Test
    void selfCallNeitherReadsNorOverwritesProxyCache() throws Exception {
        assertEquals("代理=7@1 内部=7@2 再经代理=7@1", 缓存命中.selfCalls(7));
    }

    @Test
    void 连续失效后立即读取且不影响其他键() throws Exception {
        缓存命中.withCatalog(books -> {
            // 同一个代理、同一台临时 Redis 连续写删，不加入 sleep。另一个键必须始终命中。
            assertEquals("2@1", books.title(2));
            for (int attempt = 0; attempt < 25; attempt++) {
                String current = "1@" + (attempt + 2);
                assertEquals(current, books.title(1));
                assertEquals(current, books.title(1));
                assertEquals("2@1", books.title(2));
                books.invalidate(1);
            }
            assertEquals("1@27", books.title(1));
            return null;
        });
    }
}
