package learn.c15.s05;

import java.sql.DriverManager;

// 15.05 / 02　根目录执行 sh 脚本/运行.sh 15 05 02。
// 对照主例 事务补偿.java，这次只看“重复补偿的影响行数”。
public class 示例02_重复补偿的影响行数 {
    public static void main(String[] args) throws Exception {
        // 结果不变和重复执行没有代价是不同的。第二次 SQL 仍会被发送到数据库，只是 WHERE
        // 条件已不再匹配。

        // 释放语句带有仍在预留的条件。第一次更新一行，第二、三次都没有行匹配，因而不会反复释放同一份库存。
        // 对同一订单重复执行释放操作，逐次读取数据库中的状态。
        try (var stock = DriverManager.getConnection("jdbc:h2:mem:")) {
            事务补偿.prepareStock(stock);
            事务补偿.reserve(stock);
            for (int attempt = 1; attempt <= 3; attempt++) {
                int changed = 事务补偿.release(stock);
                System.out.printf("第%d次释放，更新行数=%d，仍预留=%s%n", attempt, changed, 事务补偿.held(stock));
            }
        }
    }
}
