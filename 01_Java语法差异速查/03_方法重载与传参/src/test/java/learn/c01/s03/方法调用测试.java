package learn.c01.s03;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

// 用 clamp(99, 5, 5) 检验单点区间，避免把 min > max 误写成 min >= max。
class 方法调用测试 {
    @Test
    void handlesBothBoundsAndInteriorValues() {
        assertEquals(0, 方法调用.clamp(-1));
        assertEquals(56, 方法调用.clamp(56));
        assertEquals(100, 方法调用.clamp(101));
    }

    @Test
    void supportsCustomIntervalsIncludingASinglePoint() {
        assertEquals(-10, 方法调用.clamp(-25, -10, 40));
        assertEquals(5, 方法调用.clamp(99, 5, 5));
        assertThrows(IllegalArgumentException.class, () -> 方法调用.clamp(2, 8, 1));
    }

    @Test
    void formatsTheClampedResult() {
        assertEquals("当前进度 100%", 方法调用.label(120));
        assertEquals("当前进度 65%", 方法调用.label(65));
    }
}
