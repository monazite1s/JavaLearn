package learn.c12.s01;

import java.util.ArrayList;

// 12.01 / 02　根目录执行 sh 脚本/运行.sh 12 01 02。
// 对照主例 库存协作.java，这次只看“记录调用轨迹”。
public class 示例02_记录调用轨迹 {
    public static void main(String[] args) throws Exception {
        // 这里故意把调用参数存下来。断言结果只能回答买不买得到，调用轨迹还能回答查了哪个商品、
        // 非法请求有没有查库。

        // 记录器只在真正调用 available 时追加商品名。
        // 0 和 -1 已经让逻辑与的左侧失败，右侧不会执行，所以查询记录保持为空。
        // 手动记录依赖的每次调用，观察短路求值如何避免无效查询。
        var queries = new ArrayList<String>();
        库存协作.Stock recording = sku -> {
            queries.add(sku);
            return 1;
        };
        for (int amount : new int[]{0, -1, 2, 1}) {
            boolean allowed = 库存协作.canBuy(recording, "A", amount);
            System.out.printf("数量=%d，允许=%s，累计查询=%s%n", amount, allowed, queries);
        }
    }
}
