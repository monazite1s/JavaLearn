package learn.c05.s04;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

// 05.04 / 05　sh 脚本/运行.sh 05 04 05
// 同一份工作有两位读者。甲只愿意等一小会，乙仍然需要真实结果。
// 区分三个事实　这次 get 是否超时、某个阶段是否失败、真正的工作是否停止。
// 只让甲的副本超时，避免把乙正在等的原阶段一起改成失败。
public class 示例05_超时与任务生命期 {
    record Outcome(boolean waitTimedOut, boolean viewFailed, boolean originalDone, int later) {}

    static Outcome inspect() throws Exception {
        var resume = new CountDownLatch(1);
        var pool = Executors.newSingleThreadExecutor();
        try {
            var original = CompletableFuture.supplyAsync(() -> {
                try {
                    // 由调用方在 finally 兜底放行。未放行前不可能正常得到 42。
                    resume.await();
                    return 42;
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new java.util.concurrent.CompletionException(e);
                }
            }, pool);

            boolean timedOut = false;
            try {
                original.get(10, TimeUnit.MILLISECONDS); // 只限制这次阻塞等待
            } catch (TimeoutException expected) {
                timedOut = true;
            }

            // orTimeout 会修改接收它的 CompletableFuture 本身。先 copy，再单独给副本设期限。
            var view = original.copy().orTimeout(20, TimeUnit.MILLISECONDS);
            boolean viewFailed;
            try {
                view.get(3, TimeUnit.SECONDS); // 3 秒是实验防护，副本应先异常完成
                throw new AssertionError("尚未放行，不应成功");
            } catch (ExecutionException e) {
                if (!(e.getCause() instanceof TimeoutException)) throw e;
                viewFailed = view.isCompletedExceptionally();
            }
            // 此刻视图失败但原任务仍在等待。接下来放行后，原来的 Future 会交付 42。
            // 若去掉 copy()，给副本设的超时就会直接作用到原件。
            boolean originalDone = original.isDone();
            resume.countDown();                // 乙现在仍能拿到原始结果
            return new Outcome(timedOut, viewFailed, originalDone, original.get(3, TimeUnit.SECONDS));
        } finally {
            resume.countDown();
            pool.shutdownNow();
            pool.awaitTermination(3, TimeUnit.SECONDS);
        }
    }

    public static void main(String[] args) throws Exception {
        System.out.println(inspect());
        // CompletableFuture.cancel(true) 也不保证中断底层计算，这里的参数不控制线程中断。
        // 需要真的停止网络或数据库工作时，另设客户端超时、调用相应取消接口并释放资源。
    }
}
