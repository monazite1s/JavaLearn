package learn.c15.s05;

import java.sql.DriverManager;

// 15.05 / 01　根目录执行 sh 脚本/运行.sh 15 05 01。
// 对照主例 事务补偿.java，这次只看“提交后的回滚”。
public class 示例01_提交后的回滚 {
    public static void main(String[] args) throws Exception {
        // 区分第一次提交和后来那次未提交修改。第一次提交后再 rollback，预留仍在。
        // 本连接将 held 改成 false 后能读到自己的修改，撤销这笔尚未提交的改动，
        // 才会回到先前已提交的 true。

        // commit 已经结束预留事务，后续 rollback 无法撤销那次提交。
        // 新的事务里修改预留标记，再回滚只能撤销这一轮的修改。
        // 对已提交的数据执行回滚，再观察尚未提交的更新如何被撤销。
        try (var stock = DriverManager.getConnection("jdbc:h2:mem:")) {
            事务补偿.prepareStock(stock);
            事务补偿.reserve(stock);
            stock.rollback();
            System.out.println("预留已经提交，再回滚后仍预留=" + 事务补偿.held(stock));
            try (var sql = stock.createStatement()) {
                sql.executeUpdate("UPDATE reservations SET held=FALSE WHERE id=42");
                System.out.println("本连接看到未提交的预留状态=" + 事务补偿.held(stock));
                stock.rollback();
                System.out.println("撤销本次更新后仍预留=" + 事务补偿.held(stock));
            }
        }
    }
}
