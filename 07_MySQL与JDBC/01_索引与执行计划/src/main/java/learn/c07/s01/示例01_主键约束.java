package learn.c07.s01;

import java.sql.*;
import learn.common.练习数据库;

// 07.01 / 01　根目录执行 sh 脚本/运行.sh 07 01 01。
// 对照主例 查询计划.java，这次只看“主键约束”。
/** 同一编号能再写入一次吗？ */
public class 示例01_主键约束 {
    public static void main(String[] args) throws Exception {
        // 冲突点是批次主键，名称相同的两条茶记录本来就允许存在。
        // 第二次插入同一 id 会被数据库拒绝，这条 INSERT 没有隐含更新动作。
        // 观察到异常后还要把原记录查回来，排除误覆盖。

        // 重复插入同一主键，数据库会拒绝这次写入。23505 是本例 H2 返回的 SQLState。
        // 继续按原键查找可以确认原批次仍在。
        try (Connection db = 练习数据库.open(false)) {
            查询计划.setup(db);
            try (var stmt = db.createStatement()) {
                stmt.executeUpdate("INSERT INTO lesson_items VALUES (1,'new',9)");
            } catch (SQLIntegrityConstraintViolationException expected) {
                System.out.println("主键冲突 " + expected.getSQLState());
            }
            System.out.println("原记录仍在 " + 查询计划.ids(db, true));
        }
    }
}
