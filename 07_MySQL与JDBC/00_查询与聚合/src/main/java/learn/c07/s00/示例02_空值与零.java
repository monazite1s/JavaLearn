package learn.c07.s00;

import java.sql.*;
import learn.common.练习数据库;

// 07.00 / 02　根目录执行 sh 脚本/运行.sh 07 00 02。
// 对照主例 库存汇总.java，这次只看“空值与零”。
/** 零行匹配时怎样区分空值和零？ */
public class 示例02_空值与零 {
    public static void main(String[] args) throws Exception {
        // 没有匹配行时 COUNT 返回 0，SUM 返回 SQL NULL。
        // getInt 读取 NULL 时也会给出 0，必须紧接着调用 wasNull 判断刚才那列是否为空。
        try (Connection db = 练习数据库.open(false)) {
            库存汇总.setup(db);
            String sql = "SELECT COUNT(*), SUM(qty) FROM lesson_items WHERE qty > 99";
            try (var stmt = db.createStatement(); var rows = stmt.executeQuery(sql)) {
                rows.next();
                System.out.println("行数 " + rows.getInt(1));
                int total = rows.getInt(2);
                // wasNull 必须紧接着上一次列读取。
                System.out.println("整数 " + total + " 原列为空 " + rows.wasNull());
            }
        }
    }
}
