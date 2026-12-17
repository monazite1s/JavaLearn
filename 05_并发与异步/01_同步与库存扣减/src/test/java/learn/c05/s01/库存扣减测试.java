package learn.c05.s01;

import java.util.concurrent.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

// 对照 库存扣减.java 的行为。同时检查成功次数和最终库存。两人都返回成功、库存为零，仍然是错误的结果。
class 库存扣减测试 {
    @Test
    void example() throws Exception {
        assertTrue(new 库存扣减().buy());
    }

    @Test
    void boundary() throws Exception {
        库存扣减 shop = new 库存扣减();
        shop.buy();
        assertFalse(shop.buy());
    }

    @Test
    void onlyOneConcurrentBuyerGetsTheLastItem() throws Exception {
        var shop = new 库存扣减();
        var start = new CyclicBarrier(2);
        Callable<Boolean> buyTogether = () -> {
            start.await(3, TimeUnit.SECONDS);
            return shop.buy();
        };
        var workers = Executors.newFixedThreadPool(2);
        try {
            var a = workers.submit(buyTogether);
            var b = workers.submit(buyTogether);
            assertNotEquals(a.get(5, TimeUnit.SECONDS), b.get(5, TimeUnit.SECONDS));
            assertFalse(shop.buy());
        } finally {
            workers.shutdownNow();
        }
    }

    @Test
    void staleSnapshotsSellTwice() throws Exception {
        assertEquals(List.of(true, true), new 库存扣减().race(false));
        assertEquals(1, Collections.frequency(new 库存扣减().race(true), true));
    }
}
