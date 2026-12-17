package learn.c02.s01;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

// 对照 钱包扣款.java 的行为。余额和操作返回值都要断言，防止出现报告失败却先扣了钱的情况。
class 钱包扣款测试 {
    @Test
    void example() {
        钱包扣款.Wallet w = new 钱包扣款.Wallet();
        assertTrue(w.spend(10));
        assertEquals(0, w.balance());
    }

    @Test
    void boundary() {
        钱包扣款.Wallet w = new 钱包扣款.Wallet();
        assertFalse(w.spend(11));
        assertFalse(w.spend(0));
        assertEquals(10, w.balance());
    }

    @Test
    void depositRejectsOverflowAndAcceptsExactCapacity() {
        钱包扣款.Wallet w = new 钱包扣款.Wallet(8, 10);
        assertFalse(w.deposit(Integer.MAX_VALUE));
        assertFalse(w.deposit(-1));
        assertEquals(8, w.balance());
        assertTrue(w.deposit(2));
        assertEquals(10, w.balance());
        assertThrows(IllegalArgumentException.class, () -> new 钱包扣款.Wallet(3, 2));
    }
}
