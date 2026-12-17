package learn.c15.s05;

import java.sql.*;

// 15.05　库存已经提交，支付被明确拒绝后还能靠一次 rollback 撤销预留吗？
// 在项目根目录运行 sh 脚本/运行.sh 15 05。对应断言在 事务补偿测试.java。

// 已经提交的一笔库存预留如何撤销？
// 先按连接分组。库存库用订单 42 写入 held=true 并提交。
// 支付库使用另一条连接，支付失败时只能撤销自己还没提交的变化。
// 这个时候再对库存连接调用 rollback，之前已经提交的预留也不会倒退。
//
// 支付明确拒绝才进入这里的失败分支。若支付已完成但响应丢失，直接释放会产生另一种不一致。
// 需要记录待核对状态，查询支付结果，保存补偿执行记录并为补偿自身的失败安排重试。
// 两份内存库演示局部提交和补偿，不提供跨库原子提交。

public class 事务补偿 {
    record Outcome(boolean held, boolean paid, int releases) {}

    static void prepareStock(Connection stock) throws SQLException {
        try (var sql = stock.createStatement()) {
            sql.execute("CREATE TABLE reservations (id INT PRIMARY KEY, held BOOLEAN)");
        }
        stock.setAutoCommit(false);
    }

    static boolean held(Connection stock) throws SQLException {
        try (var sql = stock.createStatement();
             var row = sql.executeQuery("SELECT held FROM reservations WHERE id=42")) {
            if (!row.next()) throw new SQLException("预留记录丢失");
            return row.getBoolean(1);
        }
    }

    static void reserve(Connection stock) throws SQLException {
        try (var sql = stock.createStatement()) {
            sql.executeUpdate("INSERT INTO reservations VALUES (42, TRUE)");
            stock.commit();
        }
    }

    static boolean pay(Connection billing, boolean approved) throws SQLException {
        try (var sql = billing.createStatement()) {
            sql.executeUpdate("INSERT INTO payments VALUES (42)");

            // 已批准时，支付库提交，库存库保留预留。流程结束时两边都能查到相应状态。
            if (approved) billing.commit();
            else billing.rollback();
            return approved;
        }
    }

    // 补偿是一次新的业务操作。UPDATE 同时要求 id=42 和 held=true，第一次把预留改成
    // false，影响 1 行。再次收到同一释放命令时状态已不满足条件，影响 0 行。
    // 这让重复补偿不会重复释放。实际系统还要区分已经释放与根本不存在的订单。
    static int release(Connection stock) throws SQLException {
        // 同一订单重复收到补偿请求时，只有首次会命中 held=TRUE。
        try (var sql = stock.createStatement()) {
            int changed = sql.executeUpdate("UPDATE reservations SET held=FALSE WHERE id=42 AND held=TRUE");
            stock.commit();
            return changed;
        }
    }

    // order 创建两个独立的 H2 内存数据库。
    // 这里用两条 JDBC 连接模拟库存服务和支付服务的存储边界，数据不落盘，也不向任何支付机构发起请求。
    // 支付操作先写入记录，再依据批准与否选择提交或回滚。支付表中有没有订单 42，需要回查才能确认。
    static Outcome order(boolean approved) throws SQLException {
        try (var stock = DriverManager.getConnection("jdbc:h2:mem:");
             var billing = DriverManager.getConnection("jdbc:h2:mem:");
             var payments = billing.createStatement()) {
            prepareStock(stock);
            payments.execute("CREATE TABLE payments (id INT PRIMARY KEY)");
            billing.setAutoCommit(false);
            reserve(stock);
            int released = 0;

            // 明确拒付时，支付库撤销自己的记录。库存早已提交，必须另开一次更新，把 held 改成假。
            // 这个用新事务抵消先前业务效果的操作叫补偿，体现了 Saga 的思路。
            if (!pay(billing, approved)) {
                // 假设通知重复送达，再做一次释放。更新条件里同时有订单编号和 held 为真。
                // 第一次改变一行，第二次找不到仍然预留的记录，影响零行。有效释放次数只增加一次，这就是此处需要的幂等性。
                released = release(stock) + release(stock);
            }
            // 从两个库回读实际提交的状态，避免只依赖方法返回值。
            try (var charge = payments.executeQuery("SELECT id FROM payments WHERE id=42")) {
                return new Outcome(held(stock), charge.next(), released);
            }
        }
    }

    // 常见错误是把「支付请求超时」也当作明确拒付。超时时对方可能已经收款，只是答复丢失。
    // 此时直接释放会让已付款订单失去库存。实际应用需要持久化进度，核对支付结果，并处理补偿失败后的重试和告警。
    // 这个简化实验只涵盖结果已知的两条路径。
    public static void main(String[] args) throws SQLException {
        // 每轮使用全新的两个内存数据库，观察支付决定对预留的影响。
        for (boolean approved : new boolean[]{true, false}) {
            Outcome state = order(approved);
            System.out.printf("实验 批准支付=%s，库存仍预留=%s，支付记录=%s，有效释放次数=%d%n",
                approved, state.held(), state.paid(), state.releases());
        }
    }

    // 自测　把释放操作重复五次并累加受影响行数。总和应为一，最后的 held 为假。
}
