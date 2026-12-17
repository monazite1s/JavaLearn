package learn.c05.s02;

import java.util.*;
import java.util.concurrent.*;

// 05.02 / 02　根目录执行 sh 脚本/运行.sh 05 02 02。
// 对照主例 线程池调度.java，这次只看“拒绝新任务”。
/** 关闭线程池后，已经提交的工作会怎样？ */
public class 示例02_拒绝新任务 {
    public static void main(String[] args) throws Exception {
        // pool.shutdown() 关闭线程池后，
        // 再调用 submit 会抛出 RejectedExecutionException。
        // accepted.get(3, TimeUnit.SECONDS) 获取第一项结果，
        // awaitTermination 返回 true 表示池已退出。
        var pool = Executors.newSingleThreadExecutor();
        Future<Integer> accepted = pool.submit(() -> 42);
        pool.shutdown(); // 允许已提交任务完成，停止接收新任务
        try {
            pool.submit(() -> 99);
        } catch (RejectedExecutionException expected) {
            System.out.println("第二项被拒绝");
        }
        System.out.println("第一项结果 " + accepted.get(3, TimeUnit.SECONDS));
        System.out.println("池已退出 " + pool.awaitTermination(3, TimeUnit.SECONDS));
    }
}
