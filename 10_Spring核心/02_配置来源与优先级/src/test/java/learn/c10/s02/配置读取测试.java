package learn.c10.s02;

import org.junit.jupiter.api.Test;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

// 对照 配置读取.java 的行为。键不存在可以使用默认值。高优先级的值存在但无法转换时，应该看到异常。
class 配置读取测试 {
    @Test
    void fallsBackWhenKeyIsMissing() {
        assertEquals(20, 配置读取.load(Map.of()).size());
        assertEquals(12, 配置读取.load(Map.of("other", "5"), Map.of("lesson.page.size", "12")).size());
    }

    @Test
    void convertsHighestPriorityValue() {
        assertEquals(5, 配置读取.load(Map.of("lesson.page.size", "5")).size());
        assertEquals(5, 配置读取.load(Map.of("lesson.page.size", "5"), Map.of("lesson.page.size", "12")).size());
        assertEquals(-1, 配置读取.load(Map.of("lesson.page.size", "-1")).size());
    }

    @Test
    void invalidOverrideDoesNotSilentlyFallBack() {
        var error = assertThrows(org.springframework.beans.BeansException.class,
            () -> 配置读取.load(Map.of("lesson.page.size", "oops"), Map.of("lesson.page.size", "12")));
        assertInstanceOf(NumberFormatException.class, error.getMostSpecificCause());
    }
}
