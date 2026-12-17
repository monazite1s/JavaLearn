package learn.c07.s00;

import learn.common.练习数据库;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// 07.00 / 03　sh 脚本/运行.sh 07 00 03
// 页面要列出所有商品，包括从没到货的 coffee。若直接按批次分组，根本没有它的输入行。
// 所以从商品目录出发，把能匹配的批次接到右边。每个连接里只创建临时表。
public class 示例03_左连接与空行 {
    record Row(String name, long joined, long batches, long units) {}

    static void setup(Connection db) throws SQLException {
        库存汇总.setup(db);
        try (var statement = db.createStatement()) {
            statement.execute("CREATE TEMPORARY TABLE lesson_catalog (name VARCHAR(40) PRIMARY KEY)");
            statement.executeUpdate("INSERT INTO lesson_catalog VALUES ('tea'),('milk'),('coffee')");
        }
    }

    static List<Row> report(Connection db, boolean filterAfterJoin) throws SQLException {
        // 正常版本把数量筛选放在 ON 中，保留所有左表行。错误对照把相同筛选移到 WHERE。
        // milk 有一条 qty=0 的批次，所以 qty >= 0 为真。coffee 的补位行中 qty 为 NULL，
        // NULL >= 0 的结果是未知，WHERE 只留下真，coffee 就会在第二版消失。
        String condition = filterAfterJoin ? " WHERE i.qty >= 0 " : " AND i.qty >= 0 ";
        String sql = """
                SELECT c.name, COUNT(*) AS joined_rows, COUNT(i.id) AS batch_count,
                       COALESCE(SUM(i.qty), 0) AS units
                FROM lesson_catalog c
                LEFT JOIN lesson_items i ON c.name = i.name
                """ + condition + "GROUP BY c.name ORDER BY c.name";
        // 上面的拼接只在两段固定 SQL 之间选择，外部数据仍要使用参数绑定。
        // 在分组前先展开一次。coffee 对应一行 (coffee, null, null)，
        // 这是左连接补的占位行。COUNT(*) 统计到了这一行，COUNT(i.id) 只看非空主键，
        // 因此批次数仍然是 0。
        List<Row> result = new ArrayList<>();
        try (var stmt = db.prepareStatement(sql); var rows = stmt.executeQuery()) {
            while (rows.next()) {
                // coffee 的补位行会让 COUNT(*) 为 1，但右表主键缺失，COUNT(i.id) 为 0。
                result.add(new Row(rows.getString("name"), rows.getLong("joined_rows"),
                        rows.getLong("batch_count"), rows.getLong("units")));
            }
        }
        return result;
    }

    public static void main(String[] args) throws Exception {
        try (var db = 练习数据库.open("1".equals(System.getenv("USE_MYSQL")))) {
            setup(db);
            System.out.println("条件留在 ON " + report(db, false));
            System.out.println("条件移到 WHERE " + report(db, true));
        }
    }
}
