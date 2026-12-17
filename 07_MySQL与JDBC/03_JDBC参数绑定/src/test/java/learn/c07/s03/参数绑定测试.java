package learn.c07.s03;

import java.sql.*;
import learn.common.练习数据库;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

// 对照 参数绑定.java 的行为。分别绑定名称与数量，再读回含引号的名称，检查两个位置的参数没有互换。
class 参数绑定测试 {
    @Test
    void example() throws Exception {
        try (Connection db = 练习数据库.open(false)) {
            参数绑定.setup(db);
            assertEquals(2, 参数绑定.query(db, "tea"));
        }
    }

    @Test
    void boundary() throws Exception {
        try (Connection db = 练习数据库.open(false)) {
            参数绑定.setup(db);
            assertEquals(0, 参数绑定.query(db, "O'Brien"));
        }
    }

    @Test
    void twoParametersAndQuotedName() throws Exception {
        try (Connection db = 练习数据库.open(false)) {
            参数绑定.setup(db);
            assertEquals(java.util.List.of(1, 3), 参数绑定.batches(db, "tea", 3));
            assertEquals(java.util.List.of(3), 参数绑定.batches(db, "tea", 4));
            assertEquals(1, 参数绑定.add(db, 4, "O'Brien", 2));
            assertEquals(java.util.List.of(4), 参数绑定.batches(db, "O'Brien", 2));
            assertTrue(参数绑定.batches(db, "O'Brien", 3).isEmpty());
        }
    }
}
