package learn.c05.s02;

import java.util.concurrent.*;

// 05.02　等待结果超时后，后台任务一定停止了吗？
// 在项目根目录运行 sh 脚本/运行.sh 05 02。对应断言在 线程池调度测试.java。

// 一份任务从提交到结束经过哪些地方？
// Runnable 只要求执行动作。Callable<T> 能返回 T 并允许抛出受检异常。
// 调用 submit 交出任务，马上得到 Future<T> 作为结果凭据。
// 任务可能已经开始，也可能排队，启动不依赖 get。拿到凭据以后，可以先提交其它独立工作。
//
// 线程池把“执行哪个动作”和“哪条线程来执行”分开。一个工作线程会反复从队列拿任务。
// 若只有一个工人，任务 A 在内部提交 B 后又阻塞等 B，B 就算已经排进队列也没人能跑。
// 增加等待时间不能解决这条循环依赖。

/** 一个任务失败或迟迟没有结果，线程池还能接下一单吗？ */
public class 线程池调度 {
    // 拿到值。第一次提交用 3 作除数。计算返回 4，Future 保存结果，get 最多等待两秒。
    // 这里采用整数除法，可用 5 作除数观察截断。
    // 1. 借用池的方法只提交任务，关闭责任归创建池的调用方。
    static int calculate(ExecutorService pool, int divisor) throws Exception {
        // 这一行是提交边界。跟踪除零时的调用栈，失败发生在另一个线程，下面的 get
        // 负责把失败重新交到调用线程。
        Future<Integer> task = pool.submit(() -> 12 / divisor);
        return task.get(2, TimeUnit.SECONDS);
    }

    static int divide(int divisor) throws Exception {
        var pool = Executors.newSingleThreadExecutor();
        try {
            return calculate(pool, divisor);
        } finally {
            pool.shutdownNow();
        }
    }

    // 2. 除零发生在工作线程。即使它在 submit 返回前就已失败，失败也会记录在 Future 里。
    // get 抛出的 ExecutionException 包装了真正的 ArithmeticException。
    // 对照示例03，池子饱和时 AbortPolicy 让 submit 当场抛出拒绝异常，连 Future 都拿不到。
    static String failure(ExecutorService pool) throws Exception {
        try {
            calculate(pool, 0);
            throw new AssertionError("除零应该失败");
        } catch (ExecutionException e) {
            return e.getCause().getClass().getSimpleName();
        }
    }

    // get 超时仅结束本次等待。Future.cancel(true) 会尝试中断正在运行的任务，
    // 代码仍需要响应中断。shutdown 拒绝新任务并让已收的任务完成，shutdownNow
    // 尝试中断并返回未开始的排队任务。是否已经退出要用 awaitTermination 核实。
    // 3. 在调用方取样完成之前，任务无论如何也等不到放行信号。
    // 这样即使单步调试很慢，也能把“等待超时”和“主动取消”分两步观察。
    static boolean cancelSlow(ExecutorService pool) throws Exception {
        var gate = new CountDownLatch(1);
        Future<Void> task = pool.submit(() -> {
            gate.await();
            return null; // Callable<Void> 只表示任务结束，没有业务返回值
        });
        try {
            task.get(20, TimeUnit.MILLISECONDS);
            return false;
        } catch (TimeoutException expected) {
            System.out.println("  超时时已取消=" + task.isCancelled());
            return task.cancel(true) && task.isCancelled();
        } finally {
            gate.countDown();
        }
    }

    // 接着运行同包的示例03 让池子保持运行，追踪 4 次提交，找出哪一次先于排队的任务开始。
    // 项目根目录执行 sh 脚本/运行.sh 05 02 03。
    public static void main(String[] args) throws Exception {
        var pool = Executors.newSingleThreadExecutor();
        try {
            System.out.println("实验1 12 / 3 = " + calculate(pool, 3));
            System.out.println("实验2 原因=" + failure(pool) + "，后续=" + calculate(pool, 2));
            System.out.println("实验3 已主动取消=" + cancelSlow(pool));
            System.out.println("  后续结果=" + calculate(pool, 4));
        } finally {
            pool.shutdownNow();
            if (!pool.awaitTermination(3, TimeUnit.SECONDS))
                throw new IllegalStateException("工作线程未退出");
        }
    }

    // 捕获了 TimeoutException 就离开，会让占用唯一工作线程的任务继续排队或运行。
    // cancel(true) 可以向正在运行的任务请求中断，能否及时退出仍取决于任务是否响应。
    // 本例用可中断的 await，并在 finally 兜底放行。
    // 自测　在同一个池依次计算 12 除以 5、0、6。可先按任务捕获异常。
    // 验收时输出依次为 2、ArithmeticException、2。
}
