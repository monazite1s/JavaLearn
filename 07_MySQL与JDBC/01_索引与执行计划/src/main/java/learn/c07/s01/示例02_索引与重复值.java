package learn.c07.s01;

import java.sql.*;
import learn.common.练习数据库;

// 07.01 / 02　根目录执行 sh 脚本/运行.sh 07 01 02。
// 对照主例 查询计划.java，这次只看“索引与重复值”。
/** 普通索引会阻止重复数量吗？ */
public class 示例02_索引与重复值 {
    public static void main(String[] args) throws Exception {
        // 唯一性和查找效率是不同的目标。普通索引可以把相同 qty 的多条记录放在一起。
        // 只有主键或唯一约束才负责排除相应的重复键。

        // 普通索引允许重复的数量，批次 1 和 4 因此可以同时命中。
        // 主键保证 id 唯一，给 qty 建普通索引不会附带去重。
        try (Connection db = 练习数据库.open(false)) {
            查询计划.setup(db);
            查询计划.indexQuantity(db);
            try (var stmt = db.createStatement()) {
                stmt.executeUpdate("INSERT INTO lesson_items VALUES (4,'coffee',3)");
            }
            var matches = 查询计划.ids(db, false);
            System.out.println("命中批次 " + matches);
            System.out.println("相同数量的批次数 " + matches.size());
        }
    }
}
