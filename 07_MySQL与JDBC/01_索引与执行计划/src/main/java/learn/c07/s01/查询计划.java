package learn.c07.s01;

import java.sql.*;
import learn.common.练习数据库;
import java.util.*;

// 07.01　同一个条件建索引前后结果一致，怎样从执行计划看出访问方式的变化？
// 在项目根目录运行 sh 脚本/运行.sh 07 01。对应断言在 查询计划测试.java。

// 有了索引，为什么优化器还可能扫全表？
// 想象数据按页存放。没有合适索引时，查 qty=3 可能需要逐行检查。
// InnoDB 常用的 B+ 树索引在内部页记录导航键，叶子页按键有序，先沿少量层级找到候选区间，
// 再向后读符合条件的项。一次树查找可以排除很多不相关页。
//
// 看 EXPLAIN 时先确认 SQL 查对了批次，再看 possible_keys 候选、key
// 实际选择、type 访问方式、rows 估计检查量以及 Extra。估计值和实际返回行数不同。
// H2 只能帮你验证示例逻辑，判断 MySQL 计划应在 MySQL 核对。

/** 两个查询返回同一批茶，数据库找到它们的方式也一样吗？ */
public class 查询计划 {
    static void setup(Connection db) throws SQLException {
        try (Statement sql = db.createStatement()) {
            // 不用 IF NOT EXISTS，失败时立即停止，保证后续只操作本次临时表。
            sql.execute("CREATE TEMPORARY TABLE lesson_items (id INT PRIMARY KEY, name VARCHAR(40), qty INT)");
            sql.executeUpdate("INSERT INTO lesson_items VALUES (1,'tea',3),(2,'milk',0),(3,'tea',5)");
        }
    }

    // 对照返回值。两次结果都是 [1]。这是当前数据恰好相同，未来新增另一批三件的商品时，数量条件可能匹配多条。
    // 1. 只从两段固定 SQL 中选择，绝不拼接任意用户输入。
    static String select(boolean byId) {
        return "SELECT * FROM lesson_items WHERE " + (byId ? "id = 1" : "qty = 3");
    }

    static List<Integer> ids(Connection db, boolean byId) throws SQLException {
        var result = new ArrayList<Integer>();
        try (var stmt = db.createStatement(); var rows = stmt.executeQuery(select(byId))) {
            while (rows.next()) result.add(rows.getInt("id"));
        }
        return result;
    }

    // 比较以下两条计划。在 H2 中第一条通常含 PRIMARY_KEY，第二条显示 tableScan。
    // MySQL 可比较 type、possible_keys、key 和 rows。
    // 候选列表与最终采用的索引要分别看。
    // 2. 用元数据逐列输出，兼容 H2 文本与 MySQL 分列格式。
    static String plan(Connection db, boolean byId) throws SQLException {
        try (var stmt = db.createStatement();
             var rows = stmt.executeQuery("EXPLAIN " + select(byId))) {
            if (!rows.next()) throw new SQLException("缺少执行计划");
            var result = new StringJoiner(" ");
            var meta = rows.getMetaData();
            for (int i = 1; i <= meta.getColumnCount(); i++) {
                result.add(meta.getColumnLabel(i) + "=" + rows.getString(i));
            }
            return result.toString();
        }
    }

    // 本表有主键，InnoDB 的聚簇索引叶子保存行数据。给 qty 建普通二级索引后，叶子还带有主键。
    // 只查 id 和 qty 可能直接满足，若还需要 name，通常得用主键再查完整行，称为回表。
    // 命中太多记录时，反复回表未必划算，三行小表尤其不能用来证明性能。
    // 改变索引。建立 idx_lesson_qty 后再次执行第二条。
    // 当前 H2 版本会展示新索引，查询依旧返回 [1]。
    // MySQL 也可能因表太小选择扫描，记录实际 key 的值。
    // 3. 给当前会话的临时表补充索引，重新解释同一条查询。
    static void indexQuantity(Connection db) throws SQLException {
        try (var stmt = db.createStatement()) {
            stmt.execute("CREATE INDEX idx_lesson_qty ON lesson_items(qty)");
        }
    }

    public static void main(String[] args) throws Exception {
        try (Connection db = 练习数据库.open("1".equals(System.getenv("USE_MYSQL")))) {
            setup(db);
            System.out.println("实验1 按主键和数量分别命中=" + ids(db, true) + " / " + ids(db, false));
            System.out.println("实验2 主键计划=" + plan(db, true));
            System.out.println("  数量计划=" + plan(db, false));
            indexQuantity(db);
            System.out.println("实验3 建索引后=" + plan(db, false));
            System.out.println("  再次命中=" + ids(db, false));
        }
    }

    // 计划列出的行数是估算，不能直接推导耗时。对三条数据掐表，驱动和启动开销可能比访问记录更显著。
    // 索引还占空间，写入时也有维护成本。这里单独演示建索引，不和业务回滚实验混用。
    // 自测　把数量条件改为 5。先在 setup 中定位第三批。
    // 验收时主键查询命中 [1]，数量查询命中 [3]。
}
