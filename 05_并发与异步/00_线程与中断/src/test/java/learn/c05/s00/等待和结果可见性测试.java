package learn.c05.s00;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class 等待和结果可见性测试 {
    @Test void 收到就绪并不代表已经退出() throws Exception {
        var seen = 示例03_等待和结果可见性.inspect();
        assertEquals("准备好", seen.before());
        assertTrue(seen.alive());
        assertEquals("已结束", seen.after());
    }
}
