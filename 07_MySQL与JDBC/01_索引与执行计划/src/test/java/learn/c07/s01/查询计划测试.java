package learn.c07.s01;

import java.sql.*;
import learn.common.练习数据库;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

// 对照 查询计划.java 的行为。对照行集合与计划文本。即使计划变了，正确查询的结果仍要相同。
class 查询计划测试 {
    @Test
    void example() throws Exception {
        try (Connection db = 练习数据库.open(false)) {
            查询计划.setup(db);
            assertTrue(查询计划.plan(db, true).toUpperCase().contains("PRIMARY_KEY"));
        }
    }

    @Test
    void boundary() throws Exception {
        try (Connection db = 练习数据库.open(false)) {
            查询计划.setup(db);
            assertTrue(查询计划.plan(db, false).contains("tableScan"));
        }
    }

    @Test
    void indexChangesPlanWithoutChangingRows() throws Exception {
        try (Connection db = 练习数据库.open(false)) {
            查询计划.setup(db);
            var expected = java.util.List.of(1);
            assertEquals(expected, 查询计划.ids(db, true));
            assertEquals(expected, 查询计划.ids(db, false));
            查询计划.indexQuantity(db);
            assertTrue(查询计划.plan(db, false).toLowerCase().contains("idx_lesson_qty"));
            assertEquals(expected, 查询计划.ids(db, false));
        }
    }
}
