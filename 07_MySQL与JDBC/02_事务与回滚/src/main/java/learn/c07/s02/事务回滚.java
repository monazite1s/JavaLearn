package learn.c07.s02;

import java.sql.*;
import learn.common.练习数据库;
import java.util.*;

// 07.02　同一条扣减语句，什么时候能回滚，什么时候已经提交？
// 在项目根目录运行 sh 脚本/运行.sh 07 02。对应断言在 事务回滚测试.java。

// 为什么已经读到 2，回滚后又变成 3？
// 同一条连接代表一个数据库会话，事务把一组读写划为一个提交单元。
// 关闭自动提交后，从 3 扣到 2，当前连接立即能读到自己的修改。
// rollback 撤销未提交变化，重新查询又是 3。
// 若先 commit，之后另一次 rollback 不会撤销刚才的提交。
//
// 事务的原子性约束一起成功或撤销，一致性依靠约束与正确业务逻辑，隔离性决定并发事务如何相互观察，
// 持久性涉及提交后故障恢复。这里的临时表只用单连接验证提交与撤销，
// 不能据此宣称已验证多会话隔离或重启恢复。

// 连接默认自动提交。关闭自动提交后，多条操作可以一起提交或撤销。
// commit 确认改变，rollback 放弃本次事务尚未提交的改变。
// 当前事务可以读到自己的写入，读到了新值并不表示已经提交。这里用同一个独占连接操作支持事务的临时表。
/** 扣减库存后取消订单，如何确认库存真的恢复了？ */
public class 事务回滚 {
    static void setup(Connection db) throws SQLException {
        try (Statement sql = db.createStatement()) {
            // 不用 IF NOT EXISTS，失败时立即停止，保证后续只操作本次临时表。
            sql.execute("CREATE TEMPORARY TABLE lesson_items (id INT PRIMARY KEY, name VARCHAR(40), qty INT)");
            sql.executeUpdate("INSERT INTO lesson_items VALUES (1,'tea',3),(2,'milk',0),(3,'tea',5)");
        }
    }

    // 取消订单。初始 3。更新影响一行，事务内查询读到 2。取消分支执行回滚，之后重新查询又是 3。
    // 注意参数会在打印整行之前求值，所以中间状态先出现。
    // 1. 在同一连接上读取，既能观察事务中间值，也能观察最终值。
    static int stock(Connection db) throws SQLException {
        try (var stmt = db.createStatement();
             var rows = stmt.executeQuery("SELECT qty FROM lesson_items WHERE id = 1")) {
            if (!rows.next()) throw new SQLException("批次不存在");
            return rows.getInt(1);
        }
    }

    // 把“库存够用”和“扣减”放进同一条带条件的 UPDATE，检查受影响行数。
    // 一次请求拿到 0 行时，不能继续当作扣款成功。若还需写借阅记录，应在同一事务里一起完成。
    // 单独回滚指望修复另一个连接已经提交的更新是无效的。
    // 确认订单。同样从 3 减为 2，这次走提交分支，最终值保持 2。对照前一步，发生差异的是事务结束方式。
    // 2. 用一条语句完成检查与扣减，零行命中表示未卖出。
    static int deduct(Connection db) throws SQLException {
        try (var stmt = db.createStatement()) {
            return stmt.executeUpdate("UPDATE lesson_items SET qty = qty - 1 WHERE id = 1 AND qty > 0");
        }
    }

    // 售罄再试。连续三次请求，库存在每次结束后依次为 1、0、0。最后一次条件不满足，影响行数为 0。
    // 区分最后两次需要看更新行数，因为售出最后一件和完全没有卖出都可能看到库存为零。
    // 3. 只接收本课独占的自动提交连接，不能意外提交调用者的事务。
    static int reserve(Connection db, boolean cancel) throws SQLException {
        if (!db.getAutoCommit()) throw new IllegalStateException("连接已有事务");
        db.setAutoCommit(false);
        try {
            int changed = deduct(db);
            System.out.println("  影响行数=" + changed + " 事务内库存=" + stock(db));
            if (cancel || changed == 0) db.rollback();
            else db.commit();
        } catch (SQLException failure) {
            db.rollback();
            throw failure; // 失败连接交给外层关闭，不继续复用
        }
        db.setAutoCommit(true); // 明确结束事务之后再恢复
        return stock(db);
    }

    public static void main(String[] args) throws Exception {
        try (Connection db = 练习数据库.open("1".equals(System.getenv("USE_MYSQL")))) {
            setup(db);
            System.out.println("实验1 初始=" + stock(db) + " 取消后=" + reserve(db, true));
            System.out.println("实验2 提交后=" + reserve(db, false));
            System.out.println("实验3 继续请求三次");
            for (int i = 0; i < 3; i++) {
                System.out.println("  最终库存=" + reserve(db, false));
            }
        }
    }

    // 恢复自动提交可能导致未完成的事务被提交，不能拿它代替显式回滚。失败路径会回滚并抛出异常，由外层关闭连接。
    // 会话临时表关闭后消失，提交成功也不会让它跨连接留存。本例没有测量多个连接间的隔离行为。
    // 自测　将每次需求改为两件。可先扣减值和最低库存条件一起改。
    // 验收时从 3 开始连续提交两次，剩余均为 1，影响行数依次为 1、0。
}
