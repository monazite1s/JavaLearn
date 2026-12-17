package learn.c05.s01;

import java.util.concurrent.Callable;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

// 05.01 / 03　sh 脚本/运行.sh 05 01 03
// volatile 让对同一字段的写与后续读建立顺序。已经保存到局部变量的旧值不会跟着刷新。
// 把 ++ 拆开是为了在读写之间插入一个可控停点。屏障本身也有同步效果，
// 我们只借它展示一次合法的丢失更新，不能用这个实验去证明某次读取必然能看见什么。
public class 示例03_可见性与原子性 {
    private volatile int total;
    private final AtomicInteger atomic = new AtomicInteger();

    record Counts(int split, int indivisible) {}

    static Counts run() throws Exception {
        var counters = new 示例03_可见性与原子性();
        var bothRead = new CyclicBarrier(2);
        Callable<Void> plusOne = () -> {
            int old = counters.total;             // A 和 B 都读到 0
            bothRead.await(3, TimeUnit.SECONDS);  // 确保没人能在对方读取前写回
            counters.total = old + 1;             // 两次都写 1，后写覆盖先写
            counters.atomic.incrementAndGet();    // 对共享整数做一次完整更新，两次合计为 2
            return null;
        };

        var workers = Executors.newFixedThreadPool(2);
        try {
            var a = workers.submit(plusOne);
            var b = workers.submit(plusOne); // 先交出两个任务。若在此之前等待 a，它就等不到同伴
            a.get(5, TimeUnit.SECONDS);
            b.get(5, TimeUnit.SECONDS);
            return new Counts(counters.total, counters.atomic.get());
        } finally {
            workers.shutdownNow();
            workers.awaitTermination(3, TimeUnit.SECONDS);
        }
    }

    public static void main(String[] args) throws Exception {
        System.out.println(run());
        // 单个计数器可用原子类。若还需一起记录成功用户的名字，两个独立的原子变量
        // 不保证读者看到的是同一版数据。可以围绕整个业务状态选择同一把锁。
    }
}
