package learn.c16.s01;

import java.util.function.LongSupplier;
import java.util.function.Supplier;

// 16.01　实时查询额度已经耗尽时，怎样判断用户看到的结果来自哪里？
// 在项目根目录运行 sh 脚本/运行.sh 16 01。对应断言在 限流降级测试.java。

// 额度、实际调用次数和用户看到的结果如何对应？
// 先给当前时间做整数分桶。毫秒 0 到 999 落在第一个窗口，1000 开始进入下一个。
// used 保存这个窗口已经放行的次数。前两次向源站查询，第三次即使拿到了缓存结果，
// 也没有第三次真正的源站调用。
//
// 固定窗口容易出现边界突发。999 毫秒的两次和 1000 毫秒的两次可在很短时间内一起通过。
// 这个示例还把整个读取放进 synchronized，慢调用会挡住同实例其他请求。
// 真实系统要分开保护额度和调用慢服务，并考虑多实例是否共享配额。

// 限流决定这次请求能否使用后端资源，降级决定拿不到额度时还能返回什么。
// 实验把两者写在 Query.read 内，使用 LongSupplier 提供单调递增的毫秒时间。
// 这样可以用确定的数字复现秒边界，不依赖 Thread.sleep 或机器执行速度。
public class 限流降级 {
    // 将毫秒数按 1000 向下整除得到窗口编号。看到新编号时把 used 清零，许可用完就提前返回。
    // 旧值只在成功得到查询结果后更新，缓存为空则返回繁忙。
    // 示例为一个固定查询服务，不可直接用它跨用户、跨商品共享数据。
    static class Query {
        private final LongSupplier millis;
        private long window = Long.MIN_VALUE;
        private int used;
        private String cached;

        Query(LongSupplier millis) {
            this.millis = millis;
        }

        // 失败也消耗一次额度。旧值只在 source 成功返回后替换。
        synchronized String read(Supplier<String> source) {
            long second = Math.floorDiv(millis.getAsLong(), 1000);
            if (second != window) {
                window = second;
                used = 0;
            }
            // 超限时不要调用 source，否则仍会把压力传到后端。
            if (used >= 2) return cached == null ? "繁忙" : "缓存 " + cached;
            // 进入源站之前就扣额度，因为一次失败的请求同样消耗了连接、时间与下游资源。
            // source.get 抛异常时，本次调用继续向外失败，赋值没有完成。
            // 额度耗尽后才走降级，之前加载成功过就返回有标记的旧值，冷启动没有旧值则返回繁忙。
            used++;
            cached = source.get();
            return "实时 " + cached;
        }
    }

    // 先执行查询再把结果包装成 Supplier，超限时依然会访问后端。
    // 本例把查询放在同步方法里便于观察状态，慢请求也会阻塞其他调用。
    // 实际系统还需处理缓存过期、多个实例配额和系统时间回拨。
    static String demo() {
        var query = new Query(() -> 999);
        return query.read(() -> "A") + " / " + query.read(() -> "B")
                + " / " + query.read(() -> "C");
    }

    public static void main(String[] args) throws Exception {
        示例01_额度与旧值.main(args);
        示例02_跨秒突发.main(args);
        示例03_回源失败与冷启动.main(args);
    }

    // 自测　把实验二输入换成 0、1、999、1000，预期依次得到实时 v1、实时 v2、缓存 v2、
    // 实时 v3。用计数器确认只访问后端三次。
}
