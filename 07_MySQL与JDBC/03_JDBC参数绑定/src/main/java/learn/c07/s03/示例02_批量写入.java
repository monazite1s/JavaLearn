package learn.c07.s03;

import java.sql.*;
import learn.common.练习数据库;

// 07.03 / 02　根目录执行 sh 脚本/运行.sh 07 03 02。
// 对照主例 参数绑定.java，这次只看“批量写入”。
/** 如何积累两次参数再一起提交执行？ */
public class 示例02_批量写入 {
    public static void main(String[] args) throws Exception {
        // 批量执行可以减少交互，但批次边界和提交边界彼此独立。
        // 若要求全部成功，先确定事务范围，再看批处理失败时怎样回滚。

        // addBatch 将每组参数加入待执行批次。
        // executeBatch 返回各次更新的结果，这里的两个 1 对应两行。
        // 批量提交给驱动与事务提交是两个概念。
        try (Connection db = 练习数据库.open(false)) {
            参数绑定.setup(db);
            try (var stmt = db.prepareStatement("INSERT INTO lesson_items VALUES (?, 'tea', ?)")) {
                for (int id = 4; id <= 5; id++) {
                    stmt.setInt(1, id);
                    stmt.setInt(2, id * 2);
                    stmt.addBatch(); // 保存本轮参数，批处理本身不保证事务原子性
                }
                System.out.println("各次影响行数 " + java.util.Arrays.toString(stmt.executeBatch()));
            }
            System.out.println("新批次 " + 参数绑定.batches(db, "tea", 8));
        }
    }
}
