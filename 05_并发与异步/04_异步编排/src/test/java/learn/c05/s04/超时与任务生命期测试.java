package learn.c05.s04;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class 超时与任务生命期测试 {
    @Test void 甲超时后乙仍可收取真正的数据() throws Exception {
        var result = 示例05_超时与任务生命期.inspect();
        assertTrue(result.waitTimedOut());
        assertTrue(result.viewFailed());
        assertFalse(result.originalDone());
        assertEquals(42, result.later());
    }
}
