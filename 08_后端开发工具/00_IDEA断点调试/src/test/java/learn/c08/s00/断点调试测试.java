package learn.c08.s00;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

// 对照 断点调试.java 的行为。分别检查第三轮执行前后的值，比只检查最终和更容易定位漏掉末项的位置。
class 断点调试测试 {
    @Test
    void example() throws Exception {
        assertEquals(6, 断点调试.sum(3));
    }

    @Test
    void boundary() throws Exception {
        assertEquals(0, 断点调试.sum(0));
    }

    @Test
    void breakpointValuesMatchTheThirdIteration() {
        assertEquals(new 断点调试.Step(3, 3, 6), 断点调试.trace(4).get(2));
        assertEquals(6, 断点调试.missingLast(4));
        assertEquals(10, 断点调试.sum(4));
        assertTrue(断点调试.trace(0).isEmpty());
    }
}
