package learn.c14.s01;

import jakarta.jms.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

// 对照 消息收发.java 的行为。对比不同目的地的接收结果，再区分空字符串与等待超时后返回的 null。
class 消息收发测试 {
    @Test
    void example() throws Exception {
        assertEquals("茶", 消息收发.exchange("茶"));
    }

    @Test
    void boundary() throws Exception {
        assertNull(消息收发.exchange(null));
        assertEquals("", 消息收发.exchange(""));
    }

    @Test
    void onlyTheMatchingQueueReceivesTheOrder() throws Exception {
        assertEquals(new 消息收发.Route(null, "订单 B", null), 消息收发.route("订单 B"));
    }

    @Test
    void repeatedExchangesUseSeparateBrokers() throws Exception {
        var first = 消息收发.factory();
        var second = 消息收发.factory();
        assertNotEquals(first.getBrokerURL(), second.getBrokerURL());
        try (var connection = first.createConnection();
             var session = connection.createSession(false, Session.AUTO_ACKNOWLEDGE);
             var consumer = session.createConsumer(session.createQueue("empty"))) {
            assertThrows(IllegalArgumentException.class, () -> 消息收发.receive(consumer, 0));
        }
    }
}
