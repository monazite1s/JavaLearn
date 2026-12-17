package learn.c05.s02;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class 队列饱和与扩容测试 {
    @Test void 第三项开始时第二项仍在排队且第四项被拒绝() throws Exception {
        var state = 示例03_队列饱和与扩容.inspect();
        assertEquals(2, state.workers());
        assertEquals(1, state.queued());
        assertFalse(state.secondDone());
        assertTrue(state.rejected());
        assertEquals(22, state.sum());
    }
}
