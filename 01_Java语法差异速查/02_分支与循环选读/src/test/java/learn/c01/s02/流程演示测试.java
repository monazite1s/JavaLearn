package learn.c01.s02;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

// 让上限落在同一个偶数的两侧。5、6、7 的预期为 6、12、12，能发现少算右端点的问题。
class 流程演示测试 {
    @Test
    void includesTheLastEvenNumber() {
        assertEquals(6, 流程演示.sumEven(5));
        assertEquals(12, 流程演示.sumEven(6));
        assertEquals(12, 流程演示.sumEven(7));
    }

    @Test
    void skipsAnEmptyRange() {
        assertEquals(0, 流程演示.sumEven(-1));
        assertEquals(0, 流程演示.sumEven(1));
    }

    @Test
    void multiplicationTableIsTriangular() {
        assertEquals("1×1=1", 流程演示.productRow(1));
        assertEquals("1×3=3  2×3=6  3×3=9", 流程演示.productRow(3));
        assertTrue(流程演示.productRow(9).endsWith("9×9=81"));
    }
}
