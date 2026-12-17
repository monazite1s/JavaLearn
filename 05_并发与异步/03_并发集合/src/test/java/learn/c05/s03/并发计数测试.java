package learn.c05.s03;

import java.util.concurrent.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

// 对照 并发计数.java 的行为。
// 用相同的两个并发增量分别验证分开读写与原子合并，预期一个丢失更新，一个得到 2。
class 并发计数测试 {
    @Test
    void example() throws Exception {
        assertEquals(1000, 并发计数.count(Collections.nCopies(1000, "a")).get("a"));
    }

    @Test
    void boundary() throws Exception {
        assertTrue(并发计数.count(List.of()).isEmpty());
    }

    @Test
    void splitUpdateLosesOneIncrement() throws Exception {
        assertEquals(1, 并发计数.compare(false));
        assertEquals(2, 并发计数.compare(true));
    }

    @Test
    void distinctKeysRemainIndependent() {
        assertEquals(Map.of("tea", 2, "milk", 1), 并发计数.count(List.of("tea", "milk", "tea")));
    }
}
