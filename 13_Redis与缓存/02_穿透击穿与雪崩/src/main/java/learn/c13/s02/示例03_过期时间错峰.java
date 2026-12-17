package learn.c13.s02;

import java.util.concurrent.atomic.AtomicInteger;
import static learn.c13.s02.缓存故障.*;

// 13.02 / 03　根目录执行 sh 脚本/运行.sh 13 02 03。
// 本节的共用定义在 缓存故障.java。按住 Ctrl 或 ⌘ 点击用到的类型可以查看实现。
public class 示例03_过期时间错峰 {
    public static void main(String[] args) throws Exception {
        // 把 100 个键按除以 11 的余数分组，过期时间从 60 到 70 秒。前几次每秒只重建约十个。
        // 刻意略过中间七秒，再访问所有键，积压的过期记录会集中重建。即使过期时刻分散，实际请求分布也会影响峰值。
        缓存故障 cache = new 缓存故障();
        for (int id = 0; id < 100; id++) cache.get(id, 0, key -> "旧");
        for (int now : new int[]{60, 61, 62, 70}) {
            var loads = new AtomicInteger();
            for (int id = 0; id < 100; id++) {
                cache.get(id, now, key -> {
                    loads.incrementAndGet();
                    return "新";
                });
            }
            // 第 63 至 69 秒没有读请求，过期条目直到第 70 秒才重建。
            System.out.println("03 秒=" + now + " 本轮回源=" + loads.get());
        }
    }
}
