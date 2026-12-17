package learn.c07.s00;

import java.sql.*;
import learn.common.练习数据库;

// 07.00 / 01　根目录执行 sh 脚本/运行.sh 07 00 01。
// 对照主例 库存汇总.java，这次只看“排序与截取”。
/** 按库存从多到少，前两名是谁？ */
public class 示例01_排序与截取 {
    public static void main(String[] args) throws Exception {
        // 没有 ORDER BY 时，不要把插入顺序当成数据库的返回承诺。
        // 若两批数量相同，还要增加一个稳定的第二排序键，分页才不会因为并列项而飘动。

        // ORDER BY 的 DESC 使库存降序，id ASC 作为二级排序保证编号升序稳定。
        // LIMIT 2 截取前两条记录，故输出批次 3 库存 5 和批次 1 库存 3。
        try (Connection db = 练习数据库.open(false)) {
            库存汇总.setup(db);
            String sql = "SELECT id, qty FROM lesson_items ORDER BY qty DESC, id ASC LIMIT 2";
            try (var stmt = db.createStatement(); var rows = stmt.executeQuery(sql)) {
                // 数量相同再比较编号，使前两名有稳定顺序。
                while (rows.next()) {
                    System.out.println("批次 " + rows.getInt("id") + " 库存 " + rows.getInt("qty"));
                }
            }
        }
    }
}
