package learn.c06.s01;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

// 对照 类初始化.java 的行为。对照声明类型与实例的运行时类型，再检查重复查找拿到的 Class 身份。
class 类初始化测试 {
    @Test
    void example() throws Exception {
        String name = 类初始化.Target.class.getName();
        assertSame(类初始化.Target.class, 类初始化.load(name, false));
        assertEquals(0, 类初始化.calls);
        类初始化.load(name, true);
        assertEquals(1, 类初始化.calls);
        类初始化.load(name, true);
        assertEquals(1, 类初始化.calls);
    }

    @Test
    void boundary() throws Exception {
        assertThrows(ClassNotFoundException.class, () -> 类初始化.load("missing.Sample", true));
    }

    @Test
    void runtimeTypeDiffersFromDeclaredType() {
        Object left = "a";
        Object right = "b";
        assertTrue(类初始化.sameType(left, right));
        assertFalse(类初始化.sameType(left, 1));
    }
}
