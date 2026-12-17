package learn.c11.s04.cli;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

// 01. 像 Vitest 的 it 一样，每个 @Test 都是可单独运行的用例。JUnit 的 assertEquals 先放期望值，再放实际值。
//     把 99 和 100 放在一起核对，能抓住把 > 写成 >= 的错误。
class 报价入口测试 {
    @Test
    void 两件茶按分计价() {
        assertEquals(3980L, 报价入口.subtotal(2));
    }

    @Test
    void 数量边界包含一和九十九() {
        assertEquals(1990L, 报价入口.subtotal(1));
        assertEquals(197010L, 报价入口.subtotal(99));
        assertThrows(IllegalArgumentException.class, () -> 报价入口.subtotal(0));
        assertThrows(IllegalArgumentException.class, () -> 报价入口.subtotal(100));
    }

    // 02. assertThrows 接收 lambda 表达式作为待捕获异常的执行体，确保测试时延迟运行。NumberFormatException 是 IllegalArgumentException 的子类，断言更具体的异常能区分错误阶段，避免误报父类异常。
    @Test
    void 小数文本不能悄悄截成整数() {
        assertThrows(NumberFormatException.class, () -> 报价入口.main(new String[]{"2.5"}));
    }
}
