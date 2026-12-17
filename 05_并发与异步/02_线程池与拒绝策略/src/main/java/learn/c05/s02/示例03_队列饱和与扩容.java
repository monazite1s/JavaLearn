package learn.c05.s02;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

// 05.02 / 03　sh 脚本/运行.sh 05 02 03
// 一个核心工人、一个排队位、最多两个工人。用门闩保持两个工人都忙，模拟慢下游。
// 观察的证据是队列长度、工作线程数和拒绝异常，无需假设两个线程的日志打印顺序。
public class 示例03_队列饱和与扩容 {
    record State(int workers, int queued, boolean secondDone, boolean rejected, int sum) {}

    static State inspect() throws Exception {
        // 前两个参数请分开圈出来。corePoolSize = 1 是核心线程数，
        // maximumPoolSize = 2 是上限。
        // 第三个参数 30 配合 SECONDS 表示这里额外工作线程的空闲保留时间，队列容量另设为 1。
        var pool = new ThreadPoolExecutor(1, 2, 30, TimeUnit.SECONDS,
                new ArrayBlockingQueue<>(1), new ThreadPoolExecutor.AbortPolicy());
        var started = new CountDownLatch(2);
        var release = new CountDownLatch(1);
        Callable<Integer> slow = () -> {
            started.countDown();
            if (!release.await(10, TimeUnit.SECONDS)) throw new TimeoutException("等待放行超时");
            return 10;
        };
        try {
            var first = pool.submit(slow);       // 1. 没有工人，先建核心线程
            var second = pool.submit(() -> 2);   // 2. 达到核心数，进唯一的排队位
            var third = pool.submit(slow);       // 3. 队列已满，增员。第三项竟然先于第二项开始
            if (!started.await(3, TimeUnit.SECONDS)) throw new TimeoutException("两项尚未开始");

            int workers = pool.getPoolSize();
            int queued = pool.getQueue().size();
            boolean done = second.isDone();
            boolean rejected = false;
            try {
                pool.submit(() -> 4);            // 4. 两个都在忙，队列已满，AbortPolicy 当场拒绝
            } catch (RejectedExecutionException expected) {
                rejected = true;
            }

            release.countDown();                // 工人空出来才能领取第二项
            int sum = first.get(3, TimeUnit.SECONDS) + second.get(3, TimeUnit.SECONDS)
                    + third.get(3, TimeUnit.SECONDS);
            return new State(workers, queued, done, rejected, sum);
        } finally {
            release.countDown();
            pool.shutdownNow();
            if (!pool.awaitTermination(3, TimeUnit.SECONDS)) throw new TimeoutException("线程池未退出");
        }
    }

    public static void main(String[] args) throws Exception {
        System.out.println(inspect());
    }
}
