package learn.c02.s05;
import static learn.c02.s05.结账策略.*;

// 02.05 / 02　根目录执行 sh 脚本/运行.sh 02 05 02。
// 本节的共用定义在 结账策略.java。按住 Ctrl 或 ⌘ 点击用到的类型可以查看实现。
public class 示例02_折扣策略 {
    public static void main(String[] args) {
        // 奇数原价能区分“减掉的一半”和“最终应付的一半”。
        // 在 reduction 返回时停一下，再看 pay 是否又减了一次。

        // 立减券固定返回 5，原价 2 时由收银台托底为 0。半价券先计算优惠额，再由收银台扣除。
        // 21 元优惠 10，最终支付 11。与继承一节的学生票对照，那里向下取整的是实付价，差异来自业务约定。
        // 02 把优惠规则换成对象，比较同一张券在不同价格下的效果。
        Checkout coupon = new Checkout(new Coupon());
        Checkout half = new Checkout(new HalfOff());
        for (int price : new int[]{2, 5, 9, 20, 21}) {
            System.out.println("02 原价=" + price + " 立减后=" + coupon.pay(price)
                    + " 半价后=" + half.pay(price));
        }
    }
}
