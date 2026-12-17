package learn.c06.s03;

import java.lang.management.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

// 对照 运行指标.java 的行为。检查承诺范围内的空余量，观察第二次已用量低于第一次时差值的符号。
class 运行指标测试 {
    @Test
    void example() throws Exception {
        assertEquals("2/8 bytes", 运行指标.usage(new MemoryUsage(0,2,4,8)));
    }

    @Test
    void boundary() throws Exception {
        assertEquals("0/unknown bytes", 运行指标.usage(new MemoryUsage(0,0,0,-1)));
    }

    @Test
    void committedSpaceAndNegativeDelta() {
        var first = new MemoryUsage(0, 7, 10, 20);
        var later = new MemoryUsage(0, 3, 10, 20);
        assertEquals(3, 运行指标.available(first));
        assertEquals(-4, 运行指标.delta(first, later));
        assertThrows(IllegalArgumentException.class, () -> new MemoryUsage(0, 11, 10, 20));
    }
}
