package learn.c06.s03;

import java.lang.management.ManagementFactory;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.locks.LockSupport;

// 06.03 / 03　sh 脚本/运行.sh 06 03 03
// 假设一条请求迟迟进不了同步方法。光看它的堆栈只能知道“在等”，还要沿锁的 owner 找到持有者。
// 本实验只检查自己创建的线程。用主线程暂时占住监视器，读取快照后释放，不制造真正的死锁。
public class 示例03_寻找锁的持有者 {
    record Sample(Thread.State state, boolean callerOwnsLock, String method, boolean finished) {}

    static Sample observe() throws Exception {
        Object monitor = new Object();
        Thread waiter = new Thread(() -> enter(monitor), "reader");
        var bean = ManagementFactory.getThreadMXBean();
        long caller = Thread.currentThread().getId();
        java.lang.management.ThreadInfo sample;
        try {
            synchronized (monitor) {
                waiter.start();
                long start = System.nanoTime();
                while (true) {
                    // 线程刚启动时可能尚未到达 synchronized。等到状态符合条件再检查，不猜调度顺序。
                    sample = bean.getThreadInfo(waiter.getId(), 8);
                    if (sample != null && sample.getThreadState() == Thread.State.BLOCKED) break;
                    if (System.nanoTime() - start > TimeUnit.SECONDS.toNanos(3)) {
                        throw new TimeoutException("未观察到锁争用");
                    }
                    LockSupport.parkNanos(100_000);
                }
            } // 先离开临界区，reader 才能获得锁
        } finally {
            // 若在持锁期间等 reader 结束，会出现我等它、它等我的循环依赖。
            waiter.join(3000);
        }
        if (waiter.isAlive()) throw new TimeoutException("释放后仍未退出");
        // 保留下来的快照仍显示当时的 BLOCKED，实时线程此刻已结束。诊断要记住采样时刻。
        String method = sample.getStackTrace().length == 0 ? "不可用" : sample.getStackTrace()[0].getMethodName();
        return new Sample(sample.getThreadState(), sample.getLockOwnerId() == caller, method, !waiter.isAlive());
    }

    private static void enter(Object monitor) {
        synchronized (monitor) {
            // 能执行到这里就说明调用者已经放开同一把锁。
            if (!Thread.holdsLock(monitor)) throw new AssertionError();
        }
    }

    public static void main(String[] args) throws Exception {
        System.out.println(observe());
    }
}
