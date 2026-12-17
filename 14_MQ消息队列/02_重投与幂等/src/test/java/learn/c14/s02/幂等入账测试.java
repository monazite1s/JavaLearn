package learn.c14.s02;

import jakarta.jms.*;
import java.lang.IllegalStateException;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

// 对照 幂等入账.java 的行为。同一事件编号要比对原始金额。
// 其他数据库错误应向上传递，不能冒充已处理的重复事件。
class 幂等入账测试 {
    @Test
    void example() throws Exception {
        assertEquals(new 幂等入账.Result(false, 50), 幂等入账.run(false));
    }

    @Test
    void boundary() throws Exception {
        var result = 幂等入账.run(true);
        assertTrue(result.redelivered());
        assertEquals(50, result.total());
    }

    @Test
    void sameKeyRequiresSameAmount() throws Exception {
        try (var db = java.sql.DriverManager.getConnection("jdbc:h2:mem:")) {
            幂等入账.setup(db);
            assertTrue(幂等入账.post(db, "A", 50));
            assertFalse(幂等入账.post(db, "A", 50));
            assertThrows(IllegalStateException.class, () -> 幂等入账.post(db, "A", 80));
            assertEquals(50, 幂等入账.total(db));
            assertTrue(幂等入账.post(db, "B", 50));
            assertEquals(100, 幂等入账.total(db));
        }
    }

    @Test
    void otherDatabaseErrorsPropagate() throws Exception {
        try (var db = java.sql.DriverManager.getConnection("jdbc:h2:mem:")) {
            幂等入账.setup(db);
            assertThrows(java.sql.SQLException.class, () -> 幂等入账.post(db, null, 20));
            assertEquals(0, 幂等入账.total(db));
        }
    }
}
