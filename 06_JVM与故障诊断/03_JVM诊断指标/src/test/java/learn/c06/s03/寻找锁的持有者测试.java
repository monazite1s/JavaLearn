package learn.c06.s03;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class 寻找锁的持有者测试 {
    @Test void 既要确认所有者又要确认阻塞最终解除() throws Exception {
        var snapshot = 示例03_寻找锁的持有者.observe();
        assertEquals(Thread.State.BLOCKED, snapshot.state());
        assertTrue(snapshot.callerOwnsLock());
        assertTrue(snapshot.finished());
    }
}
