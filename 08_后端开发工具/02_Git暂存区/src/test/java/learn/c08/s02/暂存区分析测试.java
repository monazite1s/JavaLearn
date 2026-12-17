package learn.c08.s02;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

// 对照 暂存区分析.java 的行为。同一个 M 位于第一列和第二列意义不同，测试要保留空格。
class 暂存区分析测试 {
    @Test
    void example() throws Exception {
        assertEquals("已暂存新增，工作区又修改", 暂存区分析.state("AM note.txt"));
    }

    @Test
    void boundary() throws Exception {
        assertEquals("未跟踪", 暂存区分析.state("?? note.txt"));
    }

    @Test
    void whitespaceCarriesMeaning() {
        assertEquals("已暂存新增", 暂存区分析.state("A  note.txt"));
        assertEquals("只有工作区修改", 暂存区分析.state(" M note.txt"));
        assertEquals("two words", 暂存区分析.path(" M two words"));
        assertEquals(1, 暂存区分析.modified(java.util.List.of(" M a", "M  b", "?? c")));
        assertThrows(IllegalArgumentException.class, () -> 暂存区分析.path("M"));
    }
}
