package learn.c05.s00;

import java.util.*;
import java.util.concurrent.*;

// 05.00 / 02　根目录执行 sh 脚本/运行.sh 05 00 02。
// 对照主例 线程等待.java，这次只看“响应中断”。
/** 中断等待中的线程后，中断标志会怎样？ */
public class 示例02_响应中断 {
    public static void main(String[] args) throws Exception {
        // sleep 抛出 InterruptedException 时已清除中断标志，所以捕获时读到 false。
        // 调用当前线程的 interrupt 恢复标志，上层才能再次读到 true。
        var ready = new CountDownLatch(1);
        var worker = new Thread(() -> {
            ready.countDown();
            try {
                Thread.sleep(3000);
            } catch (InterruptedException e) {
                System.out.println("捕获时 " + Thread.currentThread().isInterrupted());
                Thread.currentThread().interrupt(); // 把中断继续传给上层逻辑
                System.out.println("恢复后 " + Thread.currentThread().isInterrupted());
            }
        });
        worker.start();
        if (!ready.await(2, TimeUnit.SECONDS)) throw new TimeoutException();
        // ready 只能证明线程已到达 countDown，不能证明这一刻已经睡着。
        // 若中断信号更早到达，接下来进入 sleep 时也会检查中断状态并抛异常。
        worker.interrupt();
        worker.join(4000);
        if (worker.isAlive()) throw new TimeoutException();
    }
}
