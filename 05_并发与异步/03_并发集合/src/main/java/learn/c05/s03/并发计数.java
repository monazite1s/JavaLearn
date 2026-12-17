package learn.c05.s03;

import java.util.concurrent.*;
import java.util.*;

// 05.03　为什么用了 ConcurrentHashMap，分开读写仍可能少算一次？
// 在项目根目录运行 sh 脚本/运行.sh 05 03。对应断言在 并发计数测试.java。

// 线程安全到底保证到哪一步？
// 先圈出一次业务操作需要读写的范围。ConcurrentHashMap 能安全地处理一次 get
// 或一次 put，两个调用之间允许别的线程执行。不要把单个方法的保证扩大成整个方法调用序列的保证。
//
// 一个键的更新不会自动给另一键提供事务。要把甲的余额移到乙，两个 merge 中间仍能被看见。
// 即便并发迭代没有抛异常，也不表示看到了同一瞬间的全表快照。
// 这里先等待两个 Future 完成，再核对总数。

/** 用了线程安全的 Map，为什么两次加一还可能只得到一？ */
public class 并发计数 {
    // 看清第一次插入。 输入 tea、tea、milk，首次遇到每个键写入 1，
    // 第二次遇到 tea 把旧值 1 与传入值 1 相加。输出 {milk=1, tea=2}。
    // 打印前用 TreeMap 排序，便于逐项核对。
    // 1. 缺键时直接写 1，已有键时才调用求和函数。
    static Map<String,Integer> count(List<String> words) {
        var counts = new ConcurrentHashMap<String,Integer>();
        words.parallelStream().forEach(w -> counts.merge(w, 1, Integer::sum));
        return counts;
    }

    // 2. 对照两种更新方式。让两个任务都读到旧值以后，才允许任一任务继续写。
    static int compare(boolean atomic) throws Exception {
        var map = new ConcurrentHashMap<String,Integer>();
        var both = new CyclicBarrier(2);
        Callable<Integer> update = () -> {
            // 对 tea 的第一次加一，getOrDefault 返回 0 且不写入。
            // A、B 同时拿到旧值后，各自 put(tea, 1)，第二次只是覆盖。
            // 即使每一次 get 和 put 都按计划完成，加法仍然丢失。
            // 屏障确保两份旧值都已读完，所以无须靠反复运行碰运气。
            int snapshot = map.getOrDefault("tea", 0);
            both.await(3, TimeUnit.SECONDS);
            if (atomic) {
                // merge(tea, 1, Integer::sum) 把判断与更新放入对该键的一次原子操作。
                // 若没有旧值，直接把 1 放进去。若已有 1，才调用 sum(1, 1) 得到 2。
                // 重映射函数返回 null 会删除这个映射。计算时避免慢网络调用，更新可能阻塞其他写入。
                // 3. 第二个参数 1 是增量，不能把已经加过一的旧快照再当作增量。
                return map.merge("tea", 1, Integer::sum);
            }
            map.put("tea", snapshot + 1);
            return snapshot + 1;
        };
        var workers = Executors.newFixedThreadPool(2);
        try {
            var a = workers.submit(update);
            var b = workers.submit(update);
            a.get(5, TimeUnit.SECONDS);
            b.get(5, TimeUnit.SECONDS);
            return map.get("tea"); // 等两次写都完成再验算
        } finally {
            workers.shutdownNow();
        }
    }

    // 接着运行同包的示例03 换用容量为 1 的队列，试试消费者没跟上时怎么回应调用方。
    // 项目根目录执行 sh 脚本/运行.sh 05 03 03。
    public static void main(String[] args) throws Exception {
        var counts = count(List.of("tea", "tea", "milk"));
        System.out.println("实验1 各键=" + new TreeMap<>(counts));
        System.out.println("实验2 读后覆盖=" + compare(false));
        System.out.println("实验3 原子合并=" + compare(true));
    }

    // 并行流是否真的使用多条线程受运行环境影响。危险分支用两个明确提交的任务和屏障来保证交错。
    // 还要注意，单键原子性无法保证同时读到多个键的一致快照，例如转账时不能靠两次 merge 保证整体原子。
    // 自测　把每笔增量改成 3。可先两条分支同步调整增量。验收时覆盖得到 3，原子合并得到 6。
}
