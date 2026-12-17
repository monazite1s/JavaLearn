package learn.c01.s04;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

// assertNotSame 验证两个引用指向不同数组。
// assertArrayEquals 再分别检查排序结果和输入顺序，只查返回值不足以发现原数组被修改。
class 数组统计测试 {
    @Test
    void countsPassingGradesIncludingSixty() {
        assertEquals(0, 数组统计.passed(new int[0]));
        assertEquals(2, 数组统计.passed(new int[]{59, 60, 80}));
    }

    @Test
    void distinguishesFirstOccurrenceFromNotFound() {
        assertEquals(0, 数组统计.indexOf(new int[]{60, 60}, 60));
        assertEquals(-1, 数组统计.indexOf(new int[]{59}, 60));
        assertEquals(-1, 数组统计.indexOf(new int[0], 60));
    }

    @Test
    void preservesInputOrderWhenSorting() {
        int[] original = {3, 1, 2};
        var sorted = 数组统计.sortedCopy(original);
        assertNotSame(original, sorted);
        assertArrayEquals(new int[]{1, 2, 3}, sorted);
        assertArrayEquals(new int[]{3, 1, 2}, original);
    }
}
