package learn.c13.s00;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

// 对照 键的生命周期.java 的行为。
// 分别检查过期前后的值和剩余时间，再验证有条件的第二次写入不会覆盖第一位读者。
class 键的生命周期测试 {
    @Test
    void expiresKeyWithValueAndDeadline() throws Exception {
        var state = 键的生命周期.inspect(60);
        assertEquals("Java", state.title());
        assertTrue(state.secondsLeft() > 0 && state.secondsLeft() <= 60);
        assertNull(state.afterExpiry());
        assertEquals(-2, state.missingTtl());
    }

    @Test
    void rejectsNonPositiveTtlBeforeOpeningConnection() {
        assertThrows(IllegalArgumentException.class, () -> 键的生命周期.inspect(0));
    }

    @Test
    void subsequentConditionalWriteLeavesFirstReader() throws Exception {
        var result = 键的生命周期.reserve("甲", "乙");
        assertEquals("OK", result.first());
        assertNull(result.second());
        assertEquals("甲", result.value());
    }
}
