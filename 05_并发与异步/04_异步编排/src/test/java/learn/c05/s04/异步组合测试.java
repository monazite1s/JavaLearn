package learn.c05.s04;

import java.util.concurrent.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

// 对照 异步组合.java 的行为。同时传入非法文本和合法负数，再检查组合结果是否确实等待两个输入。
class 异步组合测试 {
    @Test
    void example() throws Exception {
        assertEquals(0, 异步组合.parse(" 0 "));
    }

    @Test
    void boundary() throws Exception {
        assertEquals(-1, 异步组合.parse("abc"));
    }

    @Test
    void invalidTextDiffersFromMinusOne() throws Exception {
        assertTrue(异步组合.checked("x").isEmpty());
        assertEquals(-1, 异步组合.checked("-1").orElseThrow());
        assertThrows(ExecutionException.class, () -> 异步组合.checked(null));
    }

    @Test
    void combinationWaitsForBothValues() throws Exception {
        var delayed = new CompletableFuture<Integer>();
        var sum = 异步组合.total(异步组合.number("12"), delayed);
        assertFalse(sum.isDone());
        assertTrue(delayed.complete(3));
        assertEquals(15, sum.get(2, TimeUnit.SECONDS));
    }

    @Test
    void 先失败的一支没有取消另一支() throws Exception {
        // 使用手动阶段固定先后，不根据运行耗时猜哪条请求更快。
        var left = new CompletableFuture<Integer>();
        var right = new CompletableFuture<Integer>();
        var combined = 异步组合.total(left, right);
        var failure = new IllegalArgumentException("左侧输入无效");

        left.completeExceptionally(failure);
        assertFalse(right.isCancelled());
        assertFalse(combined.isDone());
        assertTrue(right.complete(3));

        // 右侧完成后，组合仍是失败。Integer::sum 没有机会把错误当成 0 来计算。
        var error = assertThrows(ExecutionException.class, () -> combined.get(2, TimeUnit.SECONDS));
        assertSame(failure, error.getCause());
        assertEquals(3, right.get(2, TimeUnit.SECONDS));
    }
}
