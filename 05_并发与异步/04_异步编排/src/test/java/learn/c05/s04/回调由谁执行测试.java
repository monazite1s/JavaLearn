package learn.c05.s04;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class 回调由谁执行测试 {
    @Test void 只约束显式选择的执行器() throws Exception {
        var names = 示例04_回调由谁执行.inspect();
        assertEquals("profile-worker", names.delegated());
        assertFalse(names.observed().isEmpty());
    }
}
