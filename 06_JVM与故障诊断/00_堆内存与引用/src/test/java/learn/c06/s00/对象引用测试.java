package learn.c06.s00;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

// 对照 对象引用.java 的行为。检查副本与原数组各自的内容，避免结果看似正确却改动了输入。
class 对象引用测试 {
    @Test
    void example() throws Exception {
        int[] input = {2,3};
        对象引用.change(input);
        assertArrayEquals(new int[]{3,3}, input);
    }

    @Test
    void boundary() throws Exception {
        int[] empty = {};
        assertDoesNotThrow(() -> 对象引用.change(empty));
    }

    @Test
    void copyDoesNotMutateOriginal() {
        int[] source = {7};
        int[] copy = 对象引用.changedCopy(source);
        assertNotSame(source, copy);
        assertArrayEquals(new int[]{8}, copy);
        assertEquals(7, source[0]);
    }
}
