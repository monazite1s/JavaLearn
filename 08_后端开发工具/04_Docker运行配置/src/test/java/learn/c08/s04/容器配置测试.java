package learn.c08.s04;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

// 对照 容器配置.java 的行为。同时传入两个不同值，验证这里定义的命令行优先规则。
class 容器配置测试 {
    @Test
    void example() throws Exception {
        assertEquals("Hello Ada", 容器配置.greeting(" Ada "));
    }

    @Test
    void boundary() throws Exception {
        assertEquals("Hello Java", 容器配置.greeting(null));
        assertEquals("Hello Java", 容器配置.greeting(" "));
    }

    @Test
    void argumentOverridesEnvironment() {
        var env = java.util.Map.of("LESSON_NAME", "Ada");
        assertEquals("Lin", 容器配置.choose(new String[]{"Lin"}, env));
        assertEquals("Ada", 容器配置.choose(new String[]{" "}, env));
        assertNull(容器配置.choose(new String[0], java.util.Map.of()));
        assertTrue(容器配置.classLocation().endsWith("learn/c08/s04/容器配置.class"));
    }
}
