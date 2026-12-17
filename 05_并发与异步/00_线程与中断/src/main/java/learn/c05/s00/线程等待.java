package learn.c05.s00;

import java.util.concurrent.*;

// 05.00　调用 run 和 start 时，执行者是谁？
// 在项目根目录运行 sh 脚本/运行.sh 05 00。对应断言在 线程等待测试.java。

// 一个线程到底拥有和共享了什么？
// 运行一次 java 通常启动一个 JVM 进程。进程有自己的地址空间。
// 线程是进程里推进指令的执行路径，每条线程有自己的方法调用栈。
// 两个线程里同名的局部变量各有一份，但如果它们指向同一个数组，两边改的是同一份元素。
// 从两个线程都能访问到的对象开始，找出哪些状态可能被同时修改。
//
// 先画两条时间线。主线程调用 start 后继续，工作线程另走一条路。
// 两项任务能交错推进就是并发。同一时刻真的一起执行才叫并行。
// 异步让发起方先拿到控制权，稍后再收结果。若紧接着 join，主线程就可能阻塞在这里。
// 因此“启动了新线程”和“调用者不用等”是两件可以独立验证的事。

/** 直接调用 run 能把工作交给另一个线程吗？ */
public class 线程等待 {
    // 把 Runnable 看作一份动作，把 Thread 看作执行动作的人。
    // new Thread 只把二者关联起来。直接调用 run，当前线程的栈上多一层方法调用。
    // 调用 start，新线程获得独立的执行路径，调度器决定它什么时候运行。
    // start 返回并不表示任务已经完成，同一个 Thread 实例也不能启动两次。
    // 谁执行任务？在命令行通常看到 main 和 cleaner。
    // 两个 Thread 对象都命名为 cleaner，直接调用 run 时记录的却是调用者。
    // 测试比较对象身份，即使有人把两个名字改成相同字符串也能判断。
    // 1. 记录实际执行者。名称只用于展示，身份比较用线程对象。
    static Thread executor(boolean start) throws InterruptedException {
        Thread[] seen = new Thread[1];
        Thread worker = new Thread(() -> seen[0] = Thread.currentThread(), "cleaner");
        if (start) {
            worker.start();
            finish(worker);
        } else {
            worker.run();
        }
        return seen[0];
    }

    // 何时读结果？输入带空格，输出为 [Java]。工作线程修改数组，主线程确认工作线程终止后才读。
    // 线程终止前的动作对成功检测到它终止的线程可见，这就是这里不用 volatile 的原因。
    // 2. join 成功后才读取普通数组，避免把初始 null 当作结果。
    static void finish(Thread worker) throws InterruptedException {
        worker.join(3000);
        if (worker.isAlive()) {
            worker.interrupt();
            throw new IllegalStateException("任务没有按时结束");
        }
    }

    static String run(String input) throws InterruptedException {
        // 看 run(String) 里的数组。Lambda 捕获的 result
        // 变量必须保持引用不被重新赋值，result[0] 却可以写。
        // worker 写入后，主线程需要确认它已经结束，才能依靠线程终止的可见性保证读取数组。
        // join(3000) 到时也能返回，所以 finish 还要检查 isAlive。
        String[] result = new String[1];
        Thread worker = new Thread(() -> result[0] = input.strip(), "cleaner");
        worker.start();
        finish(worker);
        return result[0];
    }

    // 3. join(20) 只限制主线程的等待时间。工作线程要等 gate 打开，主线程在取样之后才开门。
    // 即使在 return 处停断点，工作线程也不会自行穿过门闩。finally 无论如何都会放行并清理。
    static boolean stillRunning() throws InterruptedException {
        var gate = new CountDownLatch(1);
        var worker = new Thread(() -> {
            try {
                gate.await();
            } catch (InterruptedException e) {
                // 中断是请求，工作线程要配合退出。await 抛出中断异常时会清除中断标志。
                // Runnable 不能直接向外抛这个受检异常，因此恢复标志，然后走到任务末尾。
                Thread.currentThread().interrupt();
            }
        });
        worker.start();
        try {
            worker.join(20);
            return worker.isAlive();
        } finally {
            gate.countDown();
            finish(worker);
        }
    }

    // 接着运行同包的示例03 把两次交接分开。先看“就绪”，再看线程终止。
    // 项目根目录执行 sh 脚本/运行.sh 05 00 03。
    public static void main(String[] args) throws Exception {
        System.out.println("实验1 run 执行者=" + executor(false).getName()
            + "，start 执行者=" + executor(true).getName());
        System.out.println("实验2 清洗结果=[" + run("  Java  ") + "]");
        System.out.println("实验3 短等待后仍存活=" + stillRunning());
    }

    // 把 join 换成 sleep(20) 只会让调用方暂时休眠，既没有验证任务结束，
    // 也无法提供这里依赖的可见性保证。再看 interrupt，它是协作式请求。
    // 等待中的线程收到中断异常后恢复标志，并从任务退出。
    // 自测　对比空白输入和带内部空格的输入。可先保留输出方括号。
    // 验收时三个空格得到 []，输入「 a b 」得到 [a b]。
}
