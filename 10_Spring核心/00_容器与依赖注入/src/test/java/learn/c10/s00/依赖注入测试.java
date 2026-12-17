package learn.c10.s00;

import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.*;

import static org.junit.jupiter.api.Assertions.*;

// 对照 依赖注入.java 的行为。
// 先在不启动容器的情况下替换策略，再检查注入的 Price 与按类型取出的对象是否为同一实例。
class 依赖注入测试 {
    @Test
    void canSwapPricingWithoutSpring() {
        var sale = new 依赖注入.Checkout(() -> 8);
        assertEquals(24, sale.total(3));
        assertEquals(0, sale.total(0));
    }

    @Test
    void injectsSharedPrice() {
        try (var context = new AnnotationConfigApplicationContext(依赖注入.class)) {
            var checkout = context.getBean(依赖注入.Checkout.class);
            assertSame(context.getBean(依赖注入.Price.class), checkout.price());
            assertSame(checkout, context.getBean(依赖注入.Checkout.class));
            assertEquals(30, checkout.total(3));
        }
    }

    @Test
    void rejectsInvalidTotals() {
        var checkout = new 依赖注入.Checkout(() -> 10);
        assertThrows(IllegalArgumentException.class, () -> checkout.total(-1));
        assertThrows(ArithmeticException.class, () -> checkout.total(Integer.MAX_VALUE));
    }
}
