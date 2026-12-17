package learn.c03.s05;

import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class 线性结构测试 {
    @Test void 中间插入必须先保护右侧未读的值() {
        var input = List.of("A","B","C");
        var result = 示例01_插入需要搬几次.insert(input, 4, 1, "X");
        assertEquals(List.of("A","X","B","C"), result.values());
        assertEquals(2, result.shifted());
        assertEquals(0, result.copied());
        assertEquals(List.of("A","B","C"), input);
    }

    @Test void 扩容复制与后缀搬移分别计数() {
        for (int i = 0; i <= 3; i++) {
            var input = List.of("A","B","C");
            var model = 示例01_插入需要搬几次.insert(input, 3, i, "X");
            var actual = new java.util.ArrayList<>(input);
            actual.add(i, "X");
            assertEquals(actual, model.values());
            assertEquals(3, model.copied());
            assertEquals(3-i, model.shifted());
        }
    }

    @Test void 空数组也能插入但不能跳过一个位置() {
        assertEquals(List.of("X"), 示例01_插入需要搬几次.insert(List.of(), 0, 0, "X").values());
        assertThrows(IndexOutOfBoundsException.class,
                () -> 示例01_插入需要搬几次.insert(List.of(), 1, 1, "X"));
        assertThrows(IllegalArgumentException.class,
                () -> 示例01_插入需要搬几次.insert(List.of("A"), 0, 0, "X"));
    }

    @Test void 同一输入按栈和队列得到相反顺序() {
        var original = List.of("输入", "加粗", "变色");
        assertEquals(original, 示例02_撤销与事件回放.drain(original, false));
        assertEquals(List.of("变色","加粗","输入"), 示例02_撤销与事件回放.drain(original, true));
        assertTrue(示例02_撤销与事件回放.drain(List.of(), true).isEmpty());
    }
}
