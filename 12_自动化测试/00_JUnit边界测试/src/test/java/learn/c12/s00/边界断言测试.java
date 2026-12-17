package learn.c12.s00;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

// 对照 边界断言.java 的行为。分别用空列表、整页两侧、非法参数和整数上界检查四类不同错误。
class 边界断言测试 {
    @Test
    void emptyListNeedsNoPages() {
        assertEquals(0, 边界断言.pages(0, 10));
    }

    // 先猜一个错误实现。“每次都加 1”能通过 19 和 21，但 20 会被算成 3。
    // 中间这个样本专门负责揭露它。
    @Test
    void roundsOnlyPartialPages() {
        // 选中边界两侧，防止只测到恰好整除的输入。
        assertEquals(2, 边界断言.pages(19, 10));
        assertEquals(2, 边界断言.pages(20, 10));
        assertEquals(3, 边界断言.pages(21, 10));
    }

    @Test
    void rejectsInvalidArgumentsBeforeDivision() {
        assertThrows(IllegalArgumentException.class, () -> 边界断言.pages(1, 0));
        assertThrows(IllegalArgumentException.class, () -> 边界断言.pages(1, -1));
        assertThrows(IllegalArgumentException.class, () -> 边界断言.pages(-1, 10));
    }

    @Test
    void avoidsOverflow() {
        assertEquals(1_073_741_824, 边界断言.pages(Integer.MAX_VALUE, 2));
        assertEquals(Integer.MAX_VALUE, 边界断言.pages(Integer.MAX_VALUE, 1));
    }
}
