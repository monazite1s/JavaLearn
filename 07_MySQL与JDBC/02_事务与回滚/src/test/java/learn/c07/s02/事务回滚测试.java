package learn.c07.s02;

import java.sql.*;
import learn.common.练习数据库;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

// 对照 事务回滚.java 的行为。库存为零时再请求不能扣成负数。
// 连接已有事务时，还要保证外层事务由调用方决定。
class 事务回滚测试 {
    @Test
    void example() throws Exception {
        try (Connection db = 练习数据库.open(false)) {
            事务回滚.setup(db);
            assertEquals(2, 事务回滚.reserve(db, false));
        }
    }

    @Test
    void boundary() throws Exception {
        try (Connection db = 练习数据库.open(false)) {
            事务回滚.setup(db);
            assertEquals(3, 事务回滚.reserve(db, true));
        }
    }

    @Test
    void reservationsStopAtZero() throws Exception {
        try (Connection db = 练习数据库.open(false)) {
            事务回滚.setup(db);
            for (int expected : new int[]{2, 1, 0, 0}) {
                assertEquals(expected, 事务回滚.reserve(db, false));
            }
        }
    }

    @Test
    void existingTransactionStaysUnderCallerControl() throws Exception {
        try (Connection db = 练习数据库.open(false)) {
            事务回滚.setup(db);
            db.setAutoCommit(false);
            assertEquals(1, 事务回滚.deduct(db));
            assertEquals(2, 事务回滚.stock(db));
            assertThrows(IllegalStateException.class, () -> 事务回滚.reserve(db, false));
            db.rollback();
            assertEquals(3, 事务回滚.stock(db));
        }
    }
}
