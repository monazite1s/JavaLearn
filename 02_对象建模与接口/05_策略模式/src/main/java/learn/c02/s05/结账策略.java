package learn.c02.s05;

// 02.05　折扣接口应该返回优惠额还是最终应付金额？
// 在项目根目录运行 sh 脚本/运行.sh 02 05。对应断言在 结账策略测试.java。

// 什么时候值得把分支提取为策略？
// 如果规则稳定且只使用一次，几个短分支就很清楚。
// 若不同页面或渠道开始各自配置门槛，原价校验、折扣算法和最终金额的限制就有了不同的变化原因。
// 把变化的计算抽成 Discount，固定流程留在 Checkout，可以分开测试。

// 策略模式适合多种算法具有同一输入和输出，且变化频繁的场景。
// 这里把“算出优惠额”抽成 Discount，把“检查原价、扣减、保证实付不为负”放进 Checkout。
// 创建收银台时传入所选策略，这种把协作对象从外部传入的方式也叫构造器注入。
public class 结账策略 {
    public static void main(String[] args) {
        // 想单独看某一步，可以直接运行对应示例的 main。
        示例01_分支计价.main(args);
        示例02_折扣策略.main(args);
        示例03_满减门槛.main(args);
    }

    static int payByBranch(int price, String kind) {
        if (price < 0) throw new IllegalArgumentException("原价不能为负");
        if ("立减".equals(kind)) return Math.max(0, price - 5);
        if ("半价".equals(kind)) return price - price / 2;
        if ("无".equals(kind)) return price;
        throw new IllegalArgumentException("未知优惠");
    }

    // 固定券、按比例减免、满减券各自维护自己的计算方法。Checkout 只保存一个 Discount 引用。
    // 创建它的代码仍需要选择优惠，选择的位置从每次结账移到了组装对象时。若只有一个稳定公式，保留简单分支也合理。
    interface Discount {
        int reduction(int price); // 返回减掉的金额，不能返回实付金额
    }

    static class Coupon implements Discount {
        public int reduction(int price) { return 5; }
    }

    static class HalfOff implements Discount {
        public int reduction(int price) {
            return price / 2; // 优惠额向下取整，奇数原价时顾客支付较大的一半
        }
    }

    static class Threshold implements Discount {
        private final int minimum;
        private final int amount;

        // Threshold(30, 8) 把门槛保存在实例字段中。
        // 测试 29、30、31 可判断比较符是否包含边界。把规则替换成另一实例不需要修改 Checkout。
        // 到 Spring 容器里，这种从外面把依赖传进来的做法就是构造器注入。
        Threshold(int minimum, int amount) {
            if (minimum < 0 || amount < 0) throw new IllegalArgumentException("优惠参数为负");
            this.minimum = minimum;
            this.amount = amount;
        }

        public int reduction(int price) {
            return price >= minimum ? amount : 0;
        }
    }

    // 若把 reduction 理解成实付金额，刚好半价的偶数样例很难发现错误。
    // 用 2 元立减 5 和 30 元减 8 分别检查零元下限和正常差额。
    // 负优惠会导致实付增加，所以在统一入口拒绝。
    static class Checkout {
        private final Discount discount;

        Checkout(Discount discount) {
            this.discount = discount;
        }

        int pay(int price) {
            if (price < 0) throw new IllegalArgumentException("原价不能为负");
            // 对象创建时把 Discount 交给构造器，结账对象随后只问 reduction(price)。
            // 接口约定结果是减免额。原价 21 时，半价策略返回 10，实付是 11。
            // 若策略误把实付金额 11 返回，外层再减一次就只收 10。偶数价格恰好掩盖这种错误。
            int saved = discount.reduction(price);
            if (saved < 0) throw new IllegalArgumentException("减免不能为负");
            return Math.max(0, price - saved);
        }
    }

    // 自测　新增 NoDiscount，返回优惠额 0。
    // 用 0、9、21 比较分支版与策略版的实付值，两者应一致。
}
