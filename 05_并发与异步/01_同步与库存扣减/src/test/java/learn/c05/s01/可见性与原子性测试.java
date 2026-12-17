package learn.c05.s01;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class 可见性与原子性测试 {
    @Test void 同样两次请求只有完整加法得到二() throws Exception {
        var result = 示例03_可见性与原子性.run();
        assertEquals(1, result.split());
        assertEquals(2, result.indivisible());
    }
}
