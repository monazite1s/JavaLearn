package learn.c16.s03;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;

// 16.03　几次很慢的请求会怎样影响平均值、P95 和 P99？
// 在项目根目录运行 sh 脚本/运行.sh 16 03。对应断言在 尾延迟分析测试.java。

// 命中率已经有九成，为什么 P95 还是慢？
// 先明确样本如何产生。每次命中记 2 毫秒，首次访问某个键或关掉缓存记 40 毫秒。
// 二十次请求交替访问 A 和 B，只有最开始两次回源。
// 命中率是 18/20，平均耗时为 (18×2 + 2×40)/20 = 5.8 毫秒。
//
// 若二十次只查同一个键，前 19 个排序值都为 2，P95 终于降到 2，最大值仍是 40。
// 小样本的 P99 会落到最后一个位置，少数请求就能改变结论。
// 这里没有真的等待这些毫秒，测的是统计规则，不能直接用于承诺生产延迟。

public class 尾延迟分析 {
    record Stats(double hitRate, int p50, int p95) {}

    static Stats simulate(List<String> requests, boolean enabled) {
        if (requests.isEmpty()) throw new IllegalArgumentException("缺少样本");
        var keys = new HashSet<String>();
        int hits = 0;
        int[] delays = new int[requests.size()];
        int i = 0;
        for (String key : requests) {
            // add 返回 false 表示此前已缓存这个键。
            boolean hit = enabled && !keys.add(key);
            if (hit) hits++;
            delays[i++] = hit ? 2 : 40;
        }
        Arrays.sort(delays);
        return new Stats((double) hits / delays.length,
                percentile(delays, 0.50), percentile(delays, 0.95));
    }

    // 百分位看的是排序后某个位置。按本例最近秩算法，P95 取向上取整的 0.95×20，也就是第 19
    // 个，下标 18。前 18 个值都是 2，第 19 个仍是 40。所以大多数人已变快，P95 却没有动。
    // simulate 使用 HashSet 保存出现过的键。
    // 每组实验从空集合开始，第一次读取某个键一定回源，此后重复请求才命中。
    // 为保证对比公平，关闭缓存和开启缓存时使用完全相同的请求序列。
    // 使用最近秩法。输入按升序排列，调用方负责排序。
    static int percentile(int[] sorted, double p) {
        if (sorted.length == 0 || !(p > 0 && p <= 1)) {
            throw new IllegalArgumentException("样本不能为空，分位参数须在 (0, 1] 内");
        }
        int rank = (int) Math.ceil(p * sorted.length);
        return sorted[rank - 1];
    }

    // 直接拿原请求顺序中的第 19 项当成 P95 会得到错误答案。还要注意不同工具可能使用插值算法。
    // 本实验只计算假设耗时，未测量 JVM 预热、网络往返、并发排队或缓存淘汰，
    // 不能据此声称真实系统获得某个倍数的加速。
    static String demo() {
        var requests = java.util.stream.IntStream.range(0, 20)
                .mapToObj(i -> i % 2 == 0 ? "A" : "B").toList();
        return simulate(requests, false) + " -> " + simulate(requests, true);
    }

    // 接着运行同包的示例04 把两次慢成功换成快速拒绝，观察延迟与成功率各自如何变化。
    // 项目根目录执行 sh 脚本/运行.sh 16 03 04。
    public static void main(String[] args) throws Exception {
        示例01_命中率与冷启动.main(args);
        示例02_分位数的下标.main(args);
        示例03_固定负载与尾部延迟.main(args);
    }

    // 自测　加入 P100，比较 20 次请求只用一个键时的 P95 和 P100。
    // 预期分别为 2 和 40，说明尾部仍有一次回源。
}
