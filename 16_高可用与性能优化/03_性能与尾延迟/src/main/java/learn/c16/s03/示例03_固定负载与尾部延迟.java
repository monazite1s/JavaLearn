package learn.c16.s03;

import java.util.stream.IntStream;
import static learn.c16.s03.尾延迟分析.*;

// 16.03 / 03　根目录执行 sh 脚本/运行.sh 16 03 03。
// 本节的共用定义在 尾延迟分析.java。按住 Ctrl 或 ⌘ 点击用到的类型可以查看实现。
public class 示例03_固定负载与尾部延迟 {
    public static void main(String[] args) throws Exception {
        // 20 个不同键时没有复用。
        // 两个不同键时命中 18 次，P50 已经降到 2，P95 对应第 19 个样本，仍是 40。
        // 只保留一个键时前 19 个样本都快，P95 才变成 2。最后一次慢请求依然存在。
        for (int distinct : new int[]{20, 2, 1}) {
            // 总量保持 20，只改变键的重复度。每轮都从冷缓存开始。
            var requests = IntStream.range(0, 20).mapToObj(i -> "K" + i % distinct).toList();
            var baseline = simulate(requests, false);
            var cached = simulate(requests, true);
            System.out.println("03 键数=" + distinct + " 无缓存=" + baseline + " 开启=" + cached);
        }
    }
}
