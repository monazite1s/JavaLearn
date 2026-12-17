package learn.c14.s00;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

// 对照 队列背压.java 的行为。写入失败不能挤掉已有消息。先取 A 后再补发 C，应依次收到 B、C。
class 队列背压测试 {
    @Test
    void example() throws Exception {
        队列背压 channel = new 队列背压();
        assertTrue(channel.send("A"));
        assertEquals("A", channel.receive());
        assertNull(channel.receive());
    }

    @Test
    void boundary() throws Exception {
        队列背压 channel = new 队列背压();
        channel.send("A");
        assertFalse(channel.send("B"));
        assertEquals("A", channel.receive());
        assertTrue(channel.send("B"));
    }

    @Test
    void failedOfferLeavesOriginalOrderIntact() throws Exception {
        var queue = new 队列背压(2);
        assertEquals(java.util.List.of("C"), queue.submit(java.util.List.of("A", "B", "C")));
        assertFalse(queue.retry("C"));
        assertEquals("A", queue.receive());
        assertTrue(queue.retry("C"));
        assertEquals(java.util.List.of("B", "C"), queue.drain());
        assertNull(queue.receive());
    }

    @Test
    void invalidCapacityIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new 队列背压(0));
    }
}
