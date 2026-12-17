package learn.c02.s05;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

// 对照 结账策略.java 的行为。比较原价 2 和 21 两个输入，分别检查实付下限和半价取整。
class 结账策略测试 {
    @Test
    void example() {
        assertEquals(15, new 结账策略.Checkout(new 结账策略.Coupon()).pay(20));
        assertEquals(10, new 结账策略.Checkout(new 结账策略.HalfOff()).pay(20));
    }

    @Test
    void boundary() {
        assertEquals(0, new 结账策略.Checkout(new 结账策略.Coupon()).pay(2));
    }

    @Test
    void thresholdIncludesMinimumAndHalfRoundsDiscountDown() {
        结账策略.Checkout checkout = new 结账策略.Checkout(new 结账策略.Threshold(30, 8));
        assertEquals(29, checkout.pay(29));
        assertEquals(22, checkout.pay(30));
        assertEquals(11, new 结账策略.Checkout(new 结账策略.HalfOff()).pay(21));
        assertThrows(IllegalArgumentException.class, () -> checkout.pay(-1));
        assertEquals(结账策略.payByBranch(21, "半价"), new 结账策略.Checkout(new 结账策略.HalfOff()).pay(21));
    }
}
