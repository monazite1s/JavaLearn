package learn.c03.s00;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

// 对照 异常恢复.java 的行为。
// 超出 int 范围和负数量分别触发解析失败和规则校验，后者没有底层转换异常。
class 异常恢复测试 {
    @Test
    void example() {
        assertEquals(0, 异常恢复.parse("0", 10));
    }

    @Test
    void boundary() {
        assertEquals(10, 异常恢复.parse("2147483648", 10));
    }

    @Test
    void quantityDistinguishesSyntaxAndDomainErrors() throws Exception {
        assertEquals(3, 异常恢复.parseQuantity(" 3 ", 1));
        异常恢复.ImportFailure invalid = assertThrows(异常恢复.ImportFailure.class, () -> 异常恢复.parseQuantity("x", 2));
        assertInstanceOf(NumberFormatException.class, invalid.getCause());
        assertEquals("第2行无法转为整数", invalid.getMessage());
        assertNull(assertThrows(异常恢复.ImportFailure.class, () -> 异常恢复.parseQuantity("-2", 3)).getCause());
    }
}
