package learn.c16.s03;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

// 对照 尾延迟分析.java 的行为。核对最近秩向上取整的边界，再用无效输入检查分位数的合法范围。
class 尾延迟分析测试 {
    @Test
    void example() {
        var requests = java.util.List.of("A", "A", "A", "B");
        assertEquals(new 尾延迟分析.Stats(0.5, 2, 40), 尾延迟分析.simulate(requests, true));
        assertEquals(new 尾延迟分析.Stats(0, 40, 40), 尾延迟分析.simulate(requests, false));
    }

    @Test
    void boundary() {
        assertThrows(IllegalArgumentException.class, () -> 尾延迟分析.simulate(java.util.List.of(), true));
        var same = java.util.Collections.nCopies(20, "A");
        assertEquals(new 尾延迟分析.Stats(0.95, 2, 2), 尾延迟分析.simulate(same, true));
    }

    @Test
    void nearestRankRoundsUpAndRejectsInvalidInput() {
        int[] sorted = {2, 2, 2, 40, 40};
        assertEquals(2, 尾延迟分析.percentile(sorted, 0.6));
        assertEquals(40, 尾延迟分析.percentile(sorted, 0.61));
        assertEquals(40, 尾延迟分析.percentile(sorted, 1));
        assertThrows(IllegalArgumentException.class, () -> 尾延迟分析.percentile(sorted, 0));
        assertThrows(IllegalArgumentException.class, () -> 尾延迟分析.percentile(sorted, Double.NaN));
    }
}
