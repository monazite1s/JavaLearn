package learn.c05.s03;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class 有界队列与背压测试 {
    @Test void 队满未接收且释放容量后可重新提交() throws Exception {
        var result = 示例03_有界队列与背压.inspect();
        assertTrue(result.accepted());
        assertTrue(result.busy());
        assertEquals("A", result.first());
        assertTrue(result.retry());
        assertEquals("B", result.second());
    }
}
