package learn.c12.s01;

import java.util.Map;

// 12.01 / 01　根目录执行 sh 脚本/运行.sh 12 01 01。
// 对照主例 库存协作.java，这次只看“手写库存替身”。
public class 示例01_手写库存替身 {
    public static void main(String[] args) throws Exception {
        // 先不使用 Mockito。A 有两件，B 只有一件，C 在表里没有记录。
        // 请求两件时依次得到 true、false、false。
        // 这里只能检查返回值，区分“没查库存”和“查了才拒绝”还需要记录调用。

        // 手写的 Stock 从本地表查库存。A 有两件，B 只有一件，缺失的键用 0。
        // 替身让这三个分支无需连接数据库即可验证。
        // 用内存表控制库存，让同一购买数量得到不同结果。
        var items = Map.of("A", 2, "B", 1);
        库存协作.Stock stock = sku -> items.getOrDefault(sku, 0);
        for (String sku : new String[]{"A", "B", "C"}) {
            boolean allowed = 库存协作.canBuy(stock, sku, 2);
            System.out.printf("商品=%s，库存=%d，可买两件=%s%n", sku, stock.available(sku), allowed);
        }
    }
}
