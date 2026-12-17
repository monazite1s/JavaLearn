package learn.c05.s02;

import java.util.*;
import java.util.concurrent.*;

// 05.02 / 01　根目录执行 sh 脚本/运行.sh 05 02 01。
// 对照主例 线程池调度.java，这次只看“顺序执行”。
/** 单线程池如何安排两个任务？ */
public class 示例01_顺序执行 {
    public static void main(String[] args) throws Exception {
        // submit 后任务就可以运行。
        // 单线程执行器依次执行两项任务，即使先取第二项的结果，get 也只影响调用者等待的顺序。
        var pool = Executors.newSingleThreadExecutor();
        try {
            var order = new ArrayList<String>();
            var a = pool.submit(() -> order.add("先提交"));
            var b = pool.submit(() -> order.add("后提交"));
            // 刻意先取第二份结果，仍然不会改变执行顺序。
            // 只有一条工作线程，因此写入 order 的动作不会并发。
            // 改成两个工作线程以后，普通 ArrayList 和固定先后顺序都不再可靠，不能只改线程数就沿用原断言。
            b.get(3, TimeUnit.SECONDS);
            a.get(3, TimeUnit.SECONDS);
            System.out.println(order);
        } finally {
            pool.shutdownNow();
        }
    }
}
