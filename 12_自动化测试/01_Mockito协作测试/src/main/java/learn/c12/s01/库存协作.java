package learn.c12.s01;

// 12.01　购买数量为零时，即使最后返回 false，为什么还要验证根本没有查询库存？
// 在项目根目录运行 sh 脚本/运行.sh 12 01。对应断言在 库存协作测试.java。

// 返回值正确，为什么还要断言没有发起调用？
// Stock 可以代表一次远程查询。即使数量为零的请求最终被拒绝，若每次都访问下游，
// 仍会产生多余延迟和负载。这里的契约有两部分，是否允许购买，以及为得出这个答案允许向外查询几次。
//
// mock 创建可控制的协作者。when(...).thenReturn(2) 安排指定参数的响应，
// 随后真正调用 canBuy，最后 verify 检查有没有按预期调用。先分清安排、执行与核对三个阶段。
// 只设置返回值并不能证明生产代码实际使用了那个依赖。

public class 库存协作 {
    // 准备。mock 创建一个实现 Stock 接口的替身。when 指定当查询 A 时返回二。
    // 这里控制的是外部依赖的答案，真正的购买逻辑仍由 canBuy 执行。
    interface Stock {
        int available(String sku);
    }

    // 数量小于等于零时，&& 左侧为假，verifyNoInteractions 应通过。
    // 把条件两端交换，结果仍可能是 false，测试却能抓住先查后拒的行为。
    // 若远端本身出错，则用 thenThrow 安排异常，确认它没有被误当成零库存。
    // 执行。请求购买两件 A，数量为正，库存等于需求，比较符号包含等号，所以返回 true。
    // 若误写成严格大于，这个样本立即失败。
    static boolean canBuy(Stock stock, String sku, int quantity) {
        // 短路求值让无效请求无需查询库存。
        return quantity > 0 && stock.available(sku) >= quantity;
    }

    public static void main(String[] args) throws Exception {
        // 再对比其他测试。非法数量要求完全没有交互，使用 verifyNoInteractions。
        // 库存一件而要买两件时，虽然也返回 false，却必须查询 B。
        // 若只断言 false，未设置返回值的整数方法默认给零，也可能碰巧通过。
        // 最后一个用例用 thenThrow 模拟查询失败，核对调用者能收到原异常，以免把服务故障误报为缺货。
        // 用可观察的替身记录调用，便于和测试里的 verify 对照。
        var queries = new java.util.ArrayList<String>();
        Stock stock = sku -> {
            queries.add(sku);
            return "A".equals(sku) ? 2 : 0;
        };
        for (int quantity : new int[]{0, -1, 2, 3}) {
            int before = queries.size();

            // 核对。assertTrue 检查购买结果。verify 默认要求指定调用发生一次。
            // verifyNoMoreInteractions 继续检查是否还有未经核对的调用，例如额外查了一次 B。
            // 只在调用次数本身有意义时做这种约束，以免测试依赖无关细节。
            boolean allowed = canBuy(stock, "A", quantity);
            System.out.printf("实验 购买 A 数量=%d，允许=%s，本次查询=%d%n",
                quantity, allowed, queries.size() - before);
        }
        System.out.println("实验 购买 B 一件=" + canBuy(stock, "B", 1));
        System.out.println("实验 查询顺序=" + queries);
    }

    // 自测　给商品 C 设置库存五，购买四件。断言允许购买，并验证只查了一次 C。
}
