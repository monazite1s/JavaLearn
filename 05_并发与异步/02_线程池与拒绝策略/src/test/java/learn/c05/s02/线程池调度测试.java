package learn.c05.s02;

import java.util.concurrent.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

// 对照 线程池调度.java 的行为。用除零触发任务失败，再提交正常计算。还要检查等待超时与主动取消的区别。
class 线程池调度测试 {
    @Test
    void example() throws Exception {
        assertEquals(6, 线程池调度.divide(2));
    }

    @Test
    void boundary() throws Exception {
        var error = assertThrows(ExecutionException.class, () -> 线程池调度.divide(0));
        assertInstanceOf(ArithmeticException.class, error.getCause());
    }

    @Test
    void poolSurvivesFailureAndCancellation() throws Exception {
        var pool = Executors.newSingleThreadExecutor();
        try {
            assertEquals("ArithmeticException", 线程池调度.failure(pool));
            assertEquals(6, 线程池调度.calculate(pool, 2));
            assertTrue(线程池调度.cancelSlow(pool));
            assertEquals(3, 线程池调度.calculate(pool, 4));
        } finally {
            pool.shutdownNow();
        }
    }
}
