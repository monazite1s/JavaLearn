package learn.c16.s01;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

// 对照 限流降级.java 的行为。跨入下一个窗口后连续两次失败，检查曾经成功读到的旧值能否继续使用。
class 限流降级测试 {
    @Test
    void example() {
        var time = new java.util.concurrent.atomic.AtomicLong(999);
        var q = new 限流降级.Query(time::get);
        assertEquals("实时 A", q.read(() -> "A"));
        assertEquals("实时 B", q.read(() -> "B"));
        assertEquals("缓存 B", q.read(() -> fail("超限仍回源")));
        time.set(1000);
        assertEquals("实时 C", q.read(() -> "C"));
    }

    @Test
    void boundary() {
        var q = new 限流降级.Query(() -> 0);
        for (int i = 0; i < 2; i++) {
            assertThrows(IllegalStateException.class, () -> q.read(() -> {
                throw new IllegalStateException();
            }));
        }
        assertEquals("繁忙", q.read(() -> fail("无额度")));
    }

    @Test
    void oldValueSurvivesTwoFailuresInNextWindow() {
        var time = new java.util.concurrent.atomic.AtomicLong();
        var q = new 限流降级.Query(time::get);
        assertEquals("实时 旧", q.read(() -> "旧"));
        time.set(1000);
        for (int i = 0; i < 2; i++) {
            assertThrows(IllegalStateException.class, () -> q.read(() -> {
                throw new IllegalStateException();
            }));
        }
        assertEquals("缓存 旧", q.read(() -> fail("超限回源")));
    }
}
