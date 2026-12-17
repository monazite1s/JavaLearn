package learn.c07.s00;

import java.sql.*;
import learn.common.练习数据库;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

// 对照 库存汇总.java 的行为。验证门槛 3 与 6 下的总量，分组后再跟踪新增、修改和删除的影响。
class 库存汇总测试 {
    @Test
    void example() throws Exception {
        try (Connection db = 练习数据库.open(false)) {
            库存汇总.setup(db);
            assertEquals(8, 库存汇总.query(db, 3));
        }
    }

    @Test
    void boundary() throws Exception {
        try (Connection db = 练习数据库.open(false)) {
            库存汇总.setup(db);
            assertEquals(0, 库存汇总.query(db, 6));
        }
    }

    @Test
    void groupingAndEdits() throws Exception {
        try (Connection db = 练习数据库.open(false)) {
            库存汇总.setup(db);
            var groups = java.util.List.of("milk:1/0", "tea:2/8");
            assertEquals(groups, 库存汇总.groups(db));
            assertEquals(java.util.List.of(10, 11, 8), 库存汇总.edit(db));
            assertEquals(groups, 库存汇总.groups(db));
        }
    }
}
