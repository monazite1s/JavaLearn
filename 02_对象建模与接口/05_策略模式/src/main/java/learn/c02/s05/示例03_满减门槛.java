package learn.c02.s05;
import static learn.c02.s05.结账策略.*;

// 02.05 / 03　根目录执行 sh 脚本/运行.sh 02 05 03。
// 本节的共用定义在 结账策略.java。按住 Ctrl 或 ⌘ 点击用到的类型可以查看实现。
public class 示例03_满减门槛 {
    public static void main(String[] args) {
        // Threshold 的两份实例保存不同的门槛与优惠额。
        // 在 29 和 30 元附近单步进入 reduction，看条件何时由假变真。
        // 满 30 减 8 从 29 跳到 22，会员券在这个区间一直减 3。
        // 03 只换配置就能复用同一个类，结账算法仍然只有一份。
        Checkout seasonal = new Checkout(new Threshold(30, 8));
        Checkout member = new Checkout(new Threshold(20, 3));
        for (int price : new int[]{19, 20, 29, 30}) {
            System.out.println("03 原价=" + price + " 活动=" + seasonal.pay(price)
                    + " 会员=" + member.pay(price));
        }
    }
}
