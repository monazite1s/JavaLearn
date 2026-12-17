package learn.c07.s02;

import java.sql.*;
import learn.common.练习数据库;

// 07.02 / 01　根目录执行 sh 脚本/运行.sh 07 02 01。
// 对照主例 事务回滚.java，这次只看“自动提交”。
/** 默认连接如何处理一次写入？ */
public class 示例01_自动提交 {
    public static void main(String[] args) throws Exception {
        // 先找 commit 到底发生在什么时候。每条语句已自动提交时，
        // 后来才决定放弃第二步并不能连带撤回第一步。

        // 第一次扣减处于自动提交模式，3 变 2 并提交。
        // 关闭自动提交后再从 2 扣到 1，回滚只能撤销本次事务中的第二次扣减。
        try (Connection db = 练习数据库.open(false)) {
            事务回滚.setup(db);
            System.out.println("自动提交 " + db.getAutoCommit());
            System.out.println("初始 " + 事务回滚.stock(db));
            System.out.println("改变行数 " + 事务回滚.deduct(db));
            // 自动提交语句已经结束，后续事务回滚不能撤销前一条。
            db.setAutoCommit(false);
            事务回滚.deduct(db);
            db.rollback();
            System.out.println("只撤销第二次后 " + 事务回滚.stock(db));
        }
    }
}
