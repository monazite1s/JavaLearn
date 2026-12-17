package learn.c07.s00;

import java.sql.*;
import learn.common.练习数据库;
import java.util.*;

// 07.00　两行茶合计八件，查不到行时怎样区分空值和总数零？
// 在项目根目录运行 sh 脚本/运行.sh 07 00。对应断言在 库存汇总测试.java。

// 查询返回一行、匹配一行和库存一件有什么区别？
// 先读 CREATE TABLE。id 是一批库存的主键，name 是商品名，qty 是这批的件数。
// 相同名字可以出现两次。COUNT(*) 问有几行，SUM(qty) 问总共几件。
// 按 name 分组后每一行的含义变成一个商品，不能再随意取某个批次的 id 当作整组编号。

/** 库存表有三条记录，为什么按商品汇总后只有两行？ */
public class 库存汇总 {
    static void setup(Connection db) throws SQLException {
        try (Statement sql = db.createStatement()) {
            // 不用 IF NOT EXISTS，失败时立即停止，保证后续只操作本次临时表。
            sql.execute("CREATE TEMPORARY TABLE lesson_items (id INT PRIMARY KEY, name VARCHAR(40), qty INT)");
            sql.executeUpdate("INSERT INTO lesson_items VALUES (1,'tea',3),(2,'milk',0),(3,'tea',5)");
        }
    }

    // 把门槛设成 3，WHERE 接受批次 1 和 3，SUM 得到 8。
    // 设成 6 后没有任何明细，无 GROUP BY 的总计仍返回一行，但 SUM 是 SQL NULL。
    // 这里 COALESCE 把它转换成 0，产品若需要区分“没有批次”和“有一批零库存”，应同时返回行数。
    // 先筛选。门槛为 3 时，批次 1 和 3 都入选，得到 8。
    // 改为 6 时没有一行满足条件，总计经过处理得到 0。
    // 1. WHERE 先选行，再把匹配的数量累加。
    static int query(Connection db, int value) throws SQLException {
        String sql = "SELECT COALESCE(SUM(qty),0) FROM lesson_items WHERE qty >= ?";
        try (var stmt = db.prepareStatement(sql)) {
            stmt.setInt(1, value);
            try (var rows = stmt.executeQuery()) {
                rows.next(); // 无 GROUP BY 的总计，即使明细为空也有一行
                return rows.getInt(1);
            }
        }
    }

    // SQL 里的 NULL 表示缺失，不能用 = NULL 去筛选，应写 IS NULL。
    // COUNT(某列) 跳过那一列为 NULL 的行，COUNT(*) 仍计算它。
    // 这一区别在左连接需要展示没有匹配记录的商品时尤其重要。
    // 再分组。输出 [milk:1/0, tea:2/8]。
    // 牛奶那一行的数量虽然为零，记录本身依然存在，所以行数为 1。两批茶被合并到同一行。
    // 2. 读出每一组。显式排序使展示结果可复核。
    static List<String> groups(Connection db) throws SQLException {
        String query = "SELECT name, COUNT(*) AS n, SUM(qty) AS units " +
            "FROM lesson_items GROUP BY name ORDER BY name";
        var result = new ArrayList<String>();
        try (var stmt = db.createStatement(); var rows = stmt.executeQuery(query)) {
            while (rows.next()) {
                result.add(rows.getString("name") + ":" + rows.getInt("n") + "/" + rows.getInt("units"));
            }
        }
        return result;
    }

    // 追踪变更。新增第 4 批牛奶两件，库存从 8 变成 10。再把该批数量加一，总量到 11。
    // 最后按主键删除新批次，总量回到 8。测试还比较分组结果，防止删错一条恰好数量相同的记录。
    // 3. 只操作本例新插入的第 4 行，记录每一步之后的总量。
    static List<Integer> edit(Connection db) throws SQLException {
        var totals = new ArrayList<Integer>();
        try (var stmt = db.createStatement()) {
            for (String sql : List.of(
                    "INSERT INTO lesson_items VALUES (4,'milk',2)",
                    "UPDATE lesson_items SET qty = qty + 1 WHERE id = 4",
                    "DELETE FROM lesson_items WHERE id = 4")) {
                if (stmt.executeUpdate(sql) != 1) throw new SQLException("预期只改变一行");
                totals.add(query(db, 0));
            }
        }
        return totals;
    }

    // 接着运行同包的示例03 追加一张商品目录，看看从未到货的商品怎样仍能出现在列表里。
    // 项目根目录执行 sh 脚本/运行.sh 07 00 03。
    public static void main(String[] args) throws Exception {
        try (Connection db = 练习数据库.open("1".equals(System.getenv("USE_MYSQL")))) {
            setup(db);
            System.out.println("实验1 门槛 3 和 6 的合计=" + query(db, 3) + " / " + query(db, 6));
            System.out.println("实验2 名称:行数/总件数=" + groups(db));
            System.out.println("实验3 插入、更新、删除后的总量=" + edit(db));
        }
    }

    // 分组后要保留总数大于零的商品，应对聚合结果使用 HAVING。
    // 若先写 WHERE qty > 0，就会连参与 COUNT 的零库存明细也一起剔除。
    // 练习更新和删除前，先用相同条件查出目标主键。
    // 自测　给汇总增加 HAVING SUM(qty) > 0。可先放在排序前。验收时只剩茶的两批八件。
}
