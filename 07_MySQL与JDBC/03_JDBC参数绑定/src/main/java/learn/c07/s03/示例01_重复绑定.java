package learn.c07.s03;

import java.sql.*;
import learn.common.练习数据库;

// 07.03 / 01　根目录执行 sh 脚本/运行.sh 07 03 01。
// 对照主例 参数绑定.java，这次只看“重复绑定”。
/** 复用一份预编译语句时哪些参数要重新设置？ */
public class 示例01_重复绑定 {
    public static void main(String[] args) throws Exception {
        // 同一句 SQL 可以重复执行。只有重新绑定的槽位才会变，若有多个参数，漏设某一个就可能沿用上次值。
        // 每轮把必需的参数完整绑定。

        // 每次 setString 都替换第一个占位符的绑定值，下一次查询使用新值。
        // 依次查到 2、1、0 行，原有记录没有被修改。
        try (Connection db = 练习数据库.open(false)) {
            参数绑定.setup(db);
            String sql = "SELECT COUNT(*) FROM lesson_items WHERE name = ?";
            try (var stmt = db.prepareStatement(sql)) {
                for (String name : new String[]{"tea", "milk", "coffee"}) {
                    stmt.setString(1, name);
                    try (var rows = stmt.executeQuery()) {
                        rows.next();
                        System.out.println(name + " 批次数 " + rows.getInt(1));
                    }
                }
            }
        }
    }
}
