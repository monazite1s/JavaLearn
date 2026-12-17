package learn.c14.s02;

import jakarta.jms.*;

// 14.02 / 02　根目录执行 sh 脚本/运行.sh 14 02 02。
// 对照主例 幂等入账.java，这次只看“事件编号去重”。
/** 相同金额的两笔不同付款应该合并吗？ */
public class 示例02_事件编号去重 {
    public static void main(String[] args) throws Exception {
        // 把同一编号再次写入分成金额相同和金额不同两组。前者可以不做任何新增，后者应保留旧值并报告数据冲突。

        // 事件 A 第一次写入使合计为 50。第二次遇到相同的业务主键，核实金额一致后跳过写入，合计仍为 50。
        // 再换一个编号观察总额。
        try (var db = java.sql.DriverManager.getConnection("jdbc:h2:mem:")) {
            幂等入账.setup(db);
            for (String id : new String[]{"A", "A", "B"}) {
                // 第二次 A 与首次内容相同，B 虽然同额却是独立付款。
                boolean inserted = 幂等入账.post(db, id, 50);
                System.out.println("事件=" + id + " 新增=" + inserted + " 合计=" + 幂等入账.total(db));
            }
            try (var sql = db.createStatement();
                 var rows = sql.executeQuery("SELECT event_id, amount FROM ledger ORDER BY event_id")) {
                while (rows.next()) System.out.println(rows.getString(1) + " 入账 " + rows.getInt(2));
            }
        }
    }
}
