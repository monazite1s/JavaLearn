package learn.c05.s04;

import java.util.*;
import java.util.concurrent.*;

// 05.04 / 02　根目录执行 sh 脚本/运行.sh 05 04 02。
// 对照主例 异步组合.java，这次只看“异常短路”。
/** 上游抛错后哪些步骤会跳过？ */
public class 示例02_异常短路 {
    public static void main(String[] args) throws Exception {
        // isCompletedExceptionally 返回 true，
        // 因 parseInt 抛异常导致 failed 处于失败状态。
        // exceptionally 捕获后恢复为 0，故 recovered.get() 输出 0。
        var failed = CompletableFuture.completedFuture("abc")
            .thenApply(Integer::parseInt)
            .thenApply(n -> {
                System.out.println("转换成功，开始加倍"); // 本轮不会打印
                return n * 2;
            });
        var recovered = failed.exceptionally(e -> 0);
        System.out.println("原阶段失败 " + failed.isCompletedExceptionally());
        System.out.println("恢复值 " + recovered.get(2, TimeUnit.SECONDS));
    }
}
