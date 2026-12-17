package learn.c03.s01;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

// 对照 订单清洗.java 的行为。同时检查原来的日期和计算后的日期，确认跨闰日计算没有修改原值。
class 订单清洗测试 {
    @Test
    void example() {
        assertEquals("java se", 订单清洗.normalize(" Java SE "));
    }

    @Test
    void boundary() {
        assertEquals("", 订单清洗.normalize("   "));
    }

    @Test
    void roundsAfterMultiplicationAndHandlesLeapYears() {
        assertEquals(new java.math.BigDecimal("10.01"), 订单清洗.total("3.335", 3));
        assertThrows(IllegalArgumentException.class, () -> 订单清洗.total("1.20", -1));
        var order = java.time.LocalDate.parse("2024-02-28");
        assertEquals("2024-02-29", 订单清洗.arrival(order, 1).toString());
        assertEquals("2024-02-28", order.toString());
    }
}
