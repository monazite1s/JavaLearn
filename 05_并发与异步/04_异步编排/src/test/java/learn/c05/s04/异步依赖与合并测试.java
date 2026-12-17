package learn.c05.s04;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

class 异步依赖与合并测试 {
    @Test void 编号到达才查昵称而未读可以先到() throws Exception {
        var lookups = new AtomicInteger();
        var id = new CompletableFuture<Integer>();
        var name = new CompletableFuture<String>();
        var unread = new CompletableFuture<Integer>();
        var page = 示例03_异步依赖与合并.page(id, key -> {
            lookups.incrementAndGet();
            return name;
        }, unread);
        unread.complete(3);
        assertEquals(0, lookups.get());
        id.complete(7);
        assertEquals(1, lookups.get());
        assertFalse(page.isDone());
        name.complete(" 小林 ");
        assertEquals("小林 · 未读 3", page.get(2, TimeUnit.SECONDS));
    }

    @Test void 昵称先到也必须等未读() throws Exception {
        var unread = new CompletableFuture<Integer>();
        var page = 示例03_异步依赖与合并.page(CompletableFuture.completedFuture(7),
                key -> CompletableFuture.completedFuture("U" + key), unread);
        assertFalse(page.isDone());
        unread.complete(0);
        assertEquals("U7 · 未读 0", page.get(2, TimeUnit.SECONDS));
    }

    @Test void 编号失败不会调用查询函数() {
        var cause = new IllegalArgumentException("缺少编号");
        var page = 示例03_异步依赖与合并.page(CompletableFuture.failedFuture(cause),
                key -> { throw new AssertionError("不应查昵称"); }, CompletableFuture.completedFuture(3));
        var error = assertThrows(ExecutionException.class, () -> page.get(2, TimeUnit.SECONDS));
        assertSame(cause, error.getCause());
    }

    @Test void 回调交回的阶段仍在等待时两种映射的完成状态不同() throws Exception {
        var input = CompletableFuture.completedFuture(7);
        var name = new CompletableFuture<String>();
        var outer = input.thenApply(key -> name);
        var flat = input.thenCompose(key -> name);
        assertTrue(outer.isDone());
        assertSame(name, outer.get(2, TimeUnit.SECONDS));
        assertFalse(flat.isDone());
        name.complete("小林");
        assertEquals("小林", flat.get(2, TimeUnit.SECONDS));
    }
}
