package learn.c03.s03;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

// 对照 清单统计.java 的行为。
// Map 的相等比较无法验证迭代顺序，因此另取 keySet 转成列表比较。
class 清单统计测试 {
    @Test
    void example() {
        assertEquals(java.util.Map.of("茶", 2, "水", 1), 清单统计.count(java.util.List.of("茶", "水", "茶")));
    }

    @Test
    void boundary() {
        assertTrue(清单统计.count(java.util.List.of()).isEmpty());
    }

    @Test
    void firstSeenOrderSurvivesRepeatedKeys() {
        var items = java.util.List.of("水", "茶", "水", "奶", "茶");
        var expected = java.util.List.of("水", "茶", "奶");
        assertEquals(expected, 清单统计.distinct(items));
        assertEquals(expected, java.util.List.copyOf(清单统计.count(items).keySet()));
        assertEquals(5, items.size());
        assertTrue(清单统计.distinct(java.util.List.of()).isEmpty());
    }
}
