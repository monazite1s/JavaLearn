package learn.c03.s02;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

// 对照 泛型复制.java 的行为。
// 先断言替换返回旧值，再读保存的新值，最后检查包含不同数值子类型的目标列表。
class 泛型复制测试 {
    @Test
    void example() {
        assertEquals("红", 泛型复制.firstOr(new String[]{"红", "蓝"}, "无"));
    }

    @Test
    void boundary() {
        assertEquals(Integer.valueOf(7), 泛型复制.firstOr(new Integer[]{}, 7));
    }

    @Test
    void boxesAndListsPreserveElementTypes() {
        泛型复制.Box<Integer> box = new 泛型复制.Box<>(8);
        assertEquals(Integer.valueOf(8), box.replace(9));
        assertEquals(Integer.valueOf(9), box.get());
        var target = new java.util.ArrayList<Number>();
        target.add(1.5);
        泛型复制.appendAll(java.util.List.of(2, 4), target);
        assertEquals(java.util.List.of(1.5, 2, 4), target);
        assertEquals(7.5, 泛型复制.sum(target));
    }
}
