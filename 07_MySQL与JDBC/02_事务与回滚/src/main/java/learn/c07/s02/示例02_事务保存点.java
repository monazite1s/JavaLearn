package learn.c07.s02;

import java.sql.*;
import learn.common.练习数据库;

// 07.02 / 02　根目录执行 sh 脚本/运行.sh 07 02 02。
// 对照主例 事务回滚.java，这次只看“事务保存点”。
/** 如何只撤销第二次扣减？ */
public class 示例02_事务保存点 {
    public static void main(String[] args) throws Exception {
        // 保存点标记的是事务内部的一个位置。回退到那里会保留之前尚未提交的工作，最终仍然需要一次提交或整笔回滚。

        // 先从 3 扣到 2，再设保存点，然后扣到 1。rollback(point) 只撤销保存点后的改动。
        // 最后提交，库存为 2。
        try (Connection db = 练习数据库.open(false)) {
            事务回滚.setup(db);
            db.setAutoCommit(false);
            try {
                事务回滚.deduct(db);
                Savepoint point = db.setSavepoint();
                事务回滚.deduct(db);
                System.out.println("撤销前 " + 事务回滚.stock(db));
                db.rollback(point);
                db.commit();
                System.out.println("保留首次扣减 " + 事务回滚.stock(db));
            } catch (SQLException e) {
                db.rollback();
                throw e;
            }
        }
    }
}
