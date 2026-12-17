package learn.c16.s02;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

// 对照 熔断恢复.java 的行为。将熔断器直接拒绝的请求与进入后端后失败的业务调用分开统计。
class 熔断恢复测试 {
    @Test
    void example() {
        assertEquals("OPEN -> HALF_OPEN -> CLOSED", 熔断恢复.demo());
    }

    @Test
    void boundary() {
        var breaker = 熔断恢复.create();
        熔断恢复.failedRequest(breaker);
        assertEquals("CLOSED", breaker.getState().name());
        熔断恢复.failedRequest(breaker);
        assertEquals("OPEN", breaker.getState().name());
        assertThrows(io.github.resilience4j.circuitbreaker.CallNotPermittedException.class,
                () -> breaker.executeRunnable(() -> fail("不应访问后端")));
        breaker.transitionToHalfOpenState();
        熔断恢复.failedRequest(breaker);
        assertEquals("OPEN", breaker.getState().name());
    }

    @Test
    void rejectedCallsDoNotIncreaseFailedBusinessCalls() {
        var breaker = 熔断恢复.opened();
        int failures = breaker.getMetrics().getNumberOfFailedCalls();
        assertThrows(io.github.resilience4j.circuitbreaker.CallNotPermittedException.class,
                () -> breaker.executeRunnable(() -> fail("拒绝后仍调用")));
        assertEquals(2, failures);
        assertEquals(failures, breaker.getMetrics().getNumberOfFailedCalls());
        assertEquals(1, breaker.getMetrics().getNumberOfNotPermittedCalls());
    }
}
