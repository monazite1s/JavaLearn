package learn.c02.s03;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

// 对照 票种汇总.java 的行为。用不同的声明类型引用同类对象，分开核对重载选择与重写分派。
class 票种汇总测试 {
    @Test
    void example() {
        assertEquals(20, 票种汇总.total(new 票种汇总.Ticket[]{new 票种汇总.Ticket(), new 票种汇总.FreeTicket()}));
    }

    @Test
    void boundary() {
        assertEquals(0, 票种汇总.total(new 票种汇总.Ticket[]{}));
    }

    @Test
    void overloadDependsOnDeclarationWhilePriceDependsOnInstance() {
        票种汇总.FreeTicket child = new 票种汇总.FreeTicket();
        票种汇总.Ticket parent = child;
        assertEquals("免票参数", 票种汇总.classify(child));
        assertEquals("一般票参数", 票种汇总.classify(parent));
        assertEquals(0, parent.price());
        assertEquals(10, 票种汇总.total(new 票种汇总.Ticket[]{parent, new 票种汇总.HalfTicket()}));
    }
}
