package learn.c16.s00;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

// 对照 健康轮询.java 的行为。对比无节点、无健康节点和节点列表缩短后的选择，不能让旧下标越界。
class 健康轮询测试 {
    @Test
    void example() {
        assertEquals(java.util.List.of("A", "C", "A"), 健康轮询.demo());
    }

    @Test
    void boundary() {
        var router = new 健康轮询.Router();
        assertTrue(router.next(java.util.List.of()).isEmpty());
        assertTrue(router.next(java.util.List.of(new 健康轮询.Node("A", false))).isEmpty());
        assertEquals("A", router.next(java.util.List.of(new 健康轮询.Node("A", true))).orElseThrow());
    }

    @Test
    void cursorWrapsAfterPoolShrinks() {
        var router = new 健康轮询.Router();
        var initial = java.util.List.of(new 健康轮询.Node("A", false), new 健康轮询.Node("B", true));
        assertEquals("B", router.next(initial).orElseThrow());
        assertEquals(2, router.cursor());
        assertEquals("C", router.next(java.util.List.of(new 健康轮询.Node("C", true))).orElseThrow());
    }
}
