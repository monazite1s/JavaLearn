package learn.c02.s00;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

// 对照 取号窗口.java 的行为。比较同一对象的两个引用，再对比复制状态得到的新对象。
// 计数相同不能证明身份相同。
class 取号窗口测试 {
    @Test
    void example() {
        取号窗口.Counter c = new 取号窗口.Counter(4);
        assertEquals(5, c.next());
        assertEquals(6, c.next());
    }

    @Test
    void boundary() {
        assertEquals(1, new 取号窗口.Counter(0).next());
    }

    @Test
    void aliasSharesStateButCopyIsIndependent() {
        取号窗口.Counter a = new 取号窗口.Counter("甲", 5);
        取号窗口.Counter alias = a;
        取号窗口.Counter copy = new 取号窗口.Counter(a.name, a.count);
        alias.next();
        assertEquals("甲=6", a.describe());
        assertEquals("甲=5", copy.describe());
        assertNotSame(a, copy);
        assertEquals("普通窗口=0", new 取号窗口.Counter(0).describe());
    }
}
