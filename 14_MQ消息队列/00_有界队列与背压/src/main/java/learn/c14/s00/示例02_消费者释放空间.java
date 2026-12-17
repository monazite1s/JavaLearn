package learn.c14.s00;

import java.util.concurrent.*;

// 14.00 / 02　根目录执行 sh 脚本/运行.sh 14 00 02。
// 对照主例 队列背压.java，这次只看“消费者释放空间”。
/** 消费者取走一笔订单，等待中的生产者能否继续？ */
public class 示例02_消费者释放空间 {
    public static void main(String[] args) throws Exception {
        // 这里只有一个位置。先用不等待的 offer 验证 A 还在时 B 无法入队。
        // 消费者启动后有两种合法顺序。它可能先取走 A，让补发立即成功，
        // 也可能在主线程已经等待空位时取走 A。无论哪一种，成功提交 B 都发生在取走 A 之后。
        var queue = new ArrayBlockingQueue<String>(1);
        queue.add("A");
        if (queue.offer("B")) throw new AssertionError("A 已占满唯一的位置");
        var worker = Executors.newSingleThreadExecutor();
        try {
            // 将消费者放到另一条线程，主线程就可以等待补发。
            var consumed = worker.submit(() -> queue.poll(2, TimeUnit.SECONDS));
            boolean sent = queue.offer("B", 2, TimeUnit.SECONDS);
            System.out.println("消费者取走=" + consumed.get(3, TimeUnit.SECONDS));
            System.out.println("补发=" + sent + " 当前队首=" + queue.peek());
        } finally {
            worker.shutdownNow();
        }
    }
}
