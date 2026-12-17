package learn.c05.s04;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

// 05.04 / 04　sh 脚本/运行.sh 05 04 04
// JS 里即使 Promise 已经兑现，then 回调也通过后续微任务执行。Java 的普通 thenApply
// 允许在当前调用栈内执行。若回调慢，它就可能拖住登记依赖或完成上一阶段的那条线程。
// Async 交给执行器调度。最终在哪里执行取决于执行器，直接执行器甚至可能在当前线程内执行。
public class 示例04_回调由谁执行 {
    record Threads(String caller, String observed, String delegated) {}

    static Threads inspect() throws Exception {
        String caller = Thread.currentThread().getName();
        var worker = Executors.newSingleThreadExecutor(job -> new Thread(job, "profile-worker"));
        try {
            var ready = CompletableFuture.completedFuture("文件内容");
            // 上游已经完成。观察本次 JDK 的行为，通用代码不应依赖普通回调一定在哪条线程上执行。
            var plain = ready.thenApply(value -> Thread.currentThread().getName());
            // 两个分支读取同一个完成值。第二个明确选择刚才创建的单线程池。
            var scheduled = ready.thenApplyAsync(value -> Thread.currentThread().getName(), worker);
            return new Threads(caller, plain.get(2, TimeUnit.SECONDS), scheduled.get(2, TimeUnit.SECONDS));
        } finally {
            worker.shutdown();
            if (!worker.awaitTermination(3, TimeUnit.SECONDS)) worker.shutdownNow();
        }
    }

    public static void main(String[] args) throws Exception {
        System.out.println(inspect());
        // 若后续还要保证运行在这个池，下一次异步调用也应明确传入 worker。
        // 前一阶段用过某个池，不代表所有后继会自动继承它。
    }
}
