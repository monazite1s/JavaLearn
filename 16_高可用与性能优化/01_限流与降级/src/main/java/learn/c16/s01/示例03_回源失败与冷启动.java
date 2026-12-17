package learn.c16.s01;

import java.util.concurrent.atomic.AtomicLong;
import static learn.c16.s01.限流降级.*;

// 16.01 / 03　根目录执行 sh 脚本/运行.sh 16 01 03。
// 本节的共用定义在 限流降级.java。按住 Ctrl 或 ⌘ 点击用到的类型可以查看实现。
public class 示例03_回源失败与冷启动 {
    public static void main(String[] args) throws Exception {
        // 抛错发生在扣额度之后、旧值赋值完成之前。先前预热过的查询仍保留旧书名，冷启动的查询没有可用内容。
        // 让两者经历完全相同的两次故障，第三次才能看出各自的降级结果。

        // 两次失败都发生在额度内，异常直接传给调用者，额度已经扣除。第三次请求才触发超限降级。
        // 比较两个 Query，冷启动时没有任何旧内容，预热过的实例则仍能读到上一个窗口保存的书名。
        var clock = new AtomicLong(0);
        for (boolean warm : new boolean[]{false, true}) {
            clock.set(0);
            Query query = new Query(clock::get);
            if (warm) query.read(() -> "旧书名");
            clock.set(1000);
            int failures = 0;
            for (int i = 0; i < 2; i++) {
                try {
                    query.read(() -> { throw new IllegalStateException("源站暂不可用"); });
                } catch (IllegalStateException failure) {
                    failures++;
                }
            }
            System.out.println("03 有旧值=" + warm + " 失败=" + failures
                    + " 超限返回=" + query.read(() -> "不应执行"));
        }
    }
}
