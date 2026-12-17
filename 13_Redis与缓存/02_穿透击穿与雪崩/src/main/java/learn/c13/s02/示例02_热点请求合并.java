package learn.c13.s02;

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.Collections;
import static learn.c13.s02.缓存故障.*;

// 13.02 / 02　根目录执行 sh 脚本/运行.sh 13 02 02。
// 本节的共用定义在 缓存故障.java。按住 Ctrl 或 ⌘ 点击用到的类型可以查看实现。
public class 示例02_热点请求合并 {
    public static void main(String[] args) throws Exception {
        // 这里传入的 61、62 是实验时钟。多条任务可以有不同的执行先后，只有边界处累计加载次数应该固定。

        // 编号 2 的有效期为 62 秒。compute 对同一键的更新按顺序处理。
        // 每批 12 个任务，最先进入的任务加载完成后，后续任务能读到它留下的结果。
        // 第 61 秒依旧命中，第 62 秒才重建。观察查询次数，不依赖线程完成次序。
        var cache = new 缓存故障();
        var reads = new AtomicInteger();
        var pool = Executors.newFixedThreadPool(4);
        try {
            for (int now : new int[]{0, 61, 62}) {
                // 2 号键的 TTL 为 62 秒。每批十二个任务竞争同一个键。
                Callable<String> job = () -> cache.get(2, now, id -> "v" + reads.incrementAndGet()).orElseThrow();
                var tasks = pool.invokeAll(Collections.nCopies(12, job), 3, TimeUnit.SECONDS);
                var values = new java.util.TreeSet<String>();
                for (var task : tasks) values.add(task.get());
                System.out.println("02 秒=" + now + " 不同结果=" + values + " 累计回源=" + reads.get());
            }
        } finally {
            pool.shutdownNow();
        }
    }
}
