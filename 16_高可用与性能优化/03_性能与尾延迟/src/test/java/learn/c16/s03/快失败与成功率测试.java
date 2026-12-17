package learn.c16.s03;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class 快失败与成功率测试 {
    @Test void 延迟改善不能掩盖两次拒绝() {
        var before = 示例04_快失败与成功率.report(false);
        var after = 示例04_快失败与成功率.report(true);
        assertEquals(20, before.total());
        assertEquals(before.total(), after.total());
        assertEquals(40, before.allP95());
        assertEquals(2, after.allP95());
        assertEquals(20, before.completed());
        assertEquals(18, after.completed());
    }
}
