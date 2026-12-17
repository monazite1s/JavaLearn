package learn.c10.s01;

import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.*;

import static org.junit.jupiter.api.Assertions.*;

// 对照 方法代理.java 的行为。先检查成功与除零都被计入尝试次数，再确认直接调用和内部调用不会额外计数。
class 方法代理测试 {
    @Test
    void countsSuccessAndFailure() {
        try (var context = new AnnotationConfigApplicationContext(方法代理.class)) {
            var calculator = context.getBean(方法代理.Calculator.class);
            var count = context.getBean(方法代理.Audit.class).attempts;
            assertEquals(2, calculator.divide(4, 2));
            assertEquals(1, count.get());
            assertThrows(ArithmeticException.class, () -> calculator.divide(1, 0));
            assertEquals(2, count.get());
        }
    }

    @Test
    void skipsDirectAndInternalCalls() {
        try (var context = new AnnotationConfigApplicationContext(方法代理.class)) {
            var count = context.getBean(方法代理.Audit.class).attempts;
            assertEquals(3, new 方法代理.Calculator().divide(6, 2));
            assertEquals(3, context.getBean(方法代理.Calculator.class).half(6));
            assertEquals(0, count.get());
        }
    }
}
