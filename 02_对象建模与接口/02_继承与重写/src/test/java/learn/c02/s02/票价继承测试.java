package learn.c02.s02;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

// 对照 票价继承.java 的行为。用负数原价检查子类是否也受到父类约束。
class 票价继承测试 {
    @Test
    void example() {
        assertEquals(20, new 票价继承.Ticket().price());
    }

    @Test
    void boundary() {
        assertEquals(10, new 票价继承.StudentTicket().price());
    }

    @Test
    void oddPriceUsesParentStateAndRoundsDown() {
        票价继承.StudentTicket ticket = new 票价继承.StudentTicket("夜场", 21);
        assertEquals(21, ticket.listPrice());
        assertEquals(11, ticket.saving());
        assertEquals("夜场 10元", ticket.description());
        assertThrows(IllegalArgumentException.class, () -> new 票价继承.StudentTicket("夜场", -1));
    }
}
