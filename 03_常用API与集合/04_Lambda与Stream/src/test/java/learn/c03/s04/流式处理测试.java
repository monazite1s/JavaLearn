package learn.c03.s04;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

// 对照 流式处理.java 的行为。
// 核对循环版与流式版的结果，并验证向 toList 返回的结果中添加元素会失败。
class 流式处理测试 {
    @Test
    void example() {
        assertEquals(java.util.List.of("60分", "85分"), 流式处理.labels(java.util.List.of(58, 60, 85)));
    }

    @Test
    void boundary() {
        assertTrue(流式处理.labels(java.util.List.of(59)).isEmpty());
    }

    @Test
    void rankingDeduplicatesNumericallyAndKeepsInput() {
        var scores = java.util.List.of(85, 100, 59, 85, 60);
        assertEquals(流式处理.byLoop(scores), 流式处理.labels(scores));
        assertEquals(java.util.List.of("60分", "85分", "100分"), 流式处理.ranked(scores));
        assertEquals(5, scores.size());
        assertThrows(UnsupportedOperationException.class, () -> 流式处理.ranked(scores).add("90分"));
    }
}
