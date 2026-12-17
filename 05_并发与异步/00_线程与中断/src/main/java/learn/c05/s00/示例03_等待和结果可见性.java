package learn.c05.s00;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

// 05.00 / 03　sh 脚本/运行.sh 05 00 03
// 目标是观察一次跨线程交接。先完成一部分，再由主线程决定什么时候继续。
// CountDownLatch 像一次性开关。计数为 1 时 await 等待，countDown 减到 0 后放行，无法再关上。
// 两条线程各用一个开关交付消息。覆盖两次写入之间的先后关系，无需猜 CPU 快慢。
public class 示例03_等待和结果可见性 {
    record Seen(String before, boolean alive, String after) {}

    static Seen inspect() throws InterruptedException, TimeoutException {
        String[] message = {"未开始"}; // 两条线程共享此数组，下面每一次读都必须有顺序保证
        var ready = new CountDownLatch(1);
        var resume = new CountDownLatch(1);
        Thread worker = new Thread(() -> {
            message[0] = "准备好";
            ready.countDown(); // 写入先于主线程成功从 ready.await 返回后的读取
            try {
                resume.await(); // 只有主线程在 finally 中放行，工作线程才可能改为“已结束”
                message[0] = "已结束";
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
            }
        }, "builder");

        worker.start();
        String first;
        boolean alive;
        try {
            if (!ready.await(3, TimeUnit.SECONDS)) throw new TimeoutException("没有收到就绪信号");
            first = message[0];
            worker.join(10); // 只等十毫秒，既没有打开 resume，也没有请求对方退出
            alive = worker.isAlive();
        } finally {
            resume.countDown(); // 就算上面抛异常也必须释放对方
            worker.join(3000);
            if (worker.isAlive()) worker.interrupt();
        }
        if (worker.isAlive()) throw new TimeoutException("任务未终止");
        // 确认终止又建立了一次可见性保证。若只 sleep 再猜，线程可能还没写完。
        return new Seen(first, alive, message[0]);
    }

    public static void main(String[] args) throws Exception {
        System.out.println(inspect());
    }
}
