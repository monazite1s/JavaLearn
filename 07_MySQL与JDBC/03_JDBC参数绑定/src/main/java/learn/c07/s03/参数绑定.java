package learn.c07.s03;

import java.sql.*;
import learn.common.练习数据库;
import java.util.*;

// 07.03　同一条查询如何换参数反复执行，字符串里的引号怎么处理？
// 在项目根目录运行 sh 脚本/运行.sh 07 03。对应断言在 参数绑定测试.java。

// JDBC 在 Java 与数据库之间具体传递什么？
// JDBC 给 Java 一套统一的数据库接口，具体驱动负责和目标数据库通信。
// Connection 管会话和事务，PreparedStatement 表达 SQL 骨架及参数，
// ResultSet 是逐行向前读取结果的游标。
// 外层资源仍在使用时才能继续从内层读取，try 括号会按相反顺序关闭资源。
//
// executeQuery 后游标在第一行之前，必须先 next。
// COUNT 查询没有匹配项也会给出 0，普通列表查询却可能第一次 next 就返回 false。
// 整数列允许 NULL 时，getInt 可能也给 0，应紧接着检查 wasNull
// 或按支持的类型读取可空包装值。写操作另看受影响行数。

/** 如何把带单引号的商品名和库存下限一起交给数据库？ */
public class 参数绑定 {
    static void setup(Connection db) throws SQLException {
        try (Statement sql = db.createStatement()) {
            // 不用 IF NOT EXISTS，失败时立即停止，保证后续只操作本次临时表。
            sql.execute("CREATE TEMPORARY TABLE lesson_items (id INT PRIMARY KEY, name VARCHAR(40), qty INT)");
            sql.executeUpdate("INSERT INTO lesson_items VALUES (1,'tea',3),(2,'milk',0),(3,'tea',5)");
        }
    }

    // 数批次。绑定 tea 后得到 2。这里统计的是名称符合的记录数，与两批茶共有八件商品是两个问题。
    // 1. 参数从 1 开始，问号外面不再加引号。
    static int query(Connection db, String value) throws SQLException {
        try (var stmt = db.prepareStatement("SELECT COUNT(*) FROM lesson_items WHERE name = ?")) {
            // prepareStatement 写明条件，setString(1, value)
            // 把文本放入第一个参数，编号从 1 开始。值里有单引号也交给驱动处理。
            // 问号只代表数据值，不能用它绑定表名或排序方向。若前端选择排序字段，应从允许的选项映射到固定 SQL。
            stmt.setString(1, value);
            try (var rows = stmt.executeQuery()) {
                rows.next();
                return rows.getInt(1);
            }
        }
    }

    // 查编号。第一处问号绑定名称，第二处绑定下限。下限 3 时两批都满足，返回 [1, 3]。
    // 改成 4 后，第一批只有三件被排除，只剩 [3]。ORDER BY 保证测试能按顺序比较。
    // 2. 同一个名字可能命中多批，按主键排序后逐行读取。
    static List<Integer> batches(Connection db, String name, int min) throws SQLException {
        var result = new ArrayList<Integer>();
        String sql = "SELECT id FROM lesson_items WHERE name = ? AND qty >= ? ORDER BY id";
        try (var stmt = db.prepareStatement(sql)) {
            stmt.setString(1, name);
            stmt.setInt(2, min);
            try (var rows = stmt.executeQuery()) {
                while (rows.next()) result.add(rows.getInt("id"));
            }
        }
        return result;
    }

    // 读回特殊字符。O'Brien 初始为零批。以编号 4 写入两件，影响一行。
    // 再用完全相同的名称查询，返回 [4]。单引号是数据的一部分，Java 代码无需给它添加 SQL 转义。
    // 3. 写入和读取都通过驱动绑定值，保留原始字符串。
    static int add(Connection db, int id, String name, int qty) throws SQLException {
        try (var stmt = db.prepareStatement("INSERT INTO lesson_items(id,name,qty) VALUES (?,?,?)")) {
            stmt.setInt(1, id);
            stmt.setString(2, name);
            stmt.setInt(3, qty);
            return stmt.executeUpdate();
        }
    }

    public static void main(String[] args) throws Exception {
        try (Connection db = 练习数据库.open("1".equals(System.getenv("USE_MYSQL")))) {
            setup(db);
            System.out.println("实验1 茶的批次数=" + query(db, "tea"));
            System.out.println("实验2 至少三件=" + batches(db, "tea", 3)
                + " 至少四件=" + batches(db, "tea", 4));
            String name = "O'Brien";
            System.out.println("实验3 写入前=" + query(db, name) + " 新增=" + add(db, 4, name, 2)
                + " 读回=" + batches(db, name, 2));
        }
    }

    // 把问号包在 SQL 单引号里会让它成为普通字符。表名、排序字段属于语句结构，也不能像数据值一样随意绑定。
    // 还要区分空结果与零计数，明细无匹配时第一次 next 就是 false，总计查询依旧返回一行。
    // 自测　查询牛奶的零库存批次。可先分别绑定 0 和 1。验收时前者返回 [2]，后者为空列表。
}
