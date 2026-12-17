package learn.c15.s06;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

// 对照 链路传播.java 的行为。对照注入和未注入请求头的调用，再核对两次独立调用不能共用一个追踪编号。
class 链路传播测试 {
    @Test
    void continuesTrace() {
        var pair = 链路传播.trace(true);
        assertEquals(pair.caller().traceIdString(), pair.receiver().traceIdString());
        assertNotEquals(pair.caller().spanId(), pair.receiver().spanId());
        assertEquals(pair.caller().spanIdString(), pair.receiver().parentIdString());
    }

    @Test
    void startsNewTraceWithoutHeaders() {
        var pair = 链路传播.trace(false);
        assertNotEquals(pair.caller().traceIdString(), pair.receiver().traceIdString());
        assertNull(pair.receiver().parentId());
    }

    @Test
    void separateCallsStartIndependentTraces() {
        var first = 链路传播.trace(true);
        var second = 链路传播.trace(true);
        assertNotEquals(first.caller().traceIdString(), second.caller().traceIdString());
        assertNull(first.caller().parentId());
        assertNull(second.caller().parentId());
    }
}
