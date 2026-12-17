package learn.c15.s03;

import java.util.concurrent.TimeUnit;

// 15.03 / 02　根目录执行 sh 脚本/运行.sh 15 03 02。
// 对照主例 远程调用.java，这次只看“读取等待时间”。
public class 示例02_读取等待时间 {
    public static void main(String[] args) throws Exception {
        // 观察两种等待时限下的结果，不要给总耗时写精确到毫秒的断言。连接与调度时间都可能计入本地测量。

        // 把读取上限从 100 毫秒改为 400 毫秒，服务仍在等待，因此两次都超时。
        // 读取上限约束一次等待，整个调用还包含建立连接和调度的耗时。
        // 对同一种迟迟不回包的行为设置两个不同的读取超时。
        远程调用.demo("/stock"); // 先完成类加载，减少首次运行开销对观察的影响。
        for (int limit : new int[]{100, 400}) {
            long start = System.nanoTime();
            String result = 远程调用.demo("/slow", limit);
            long elapsed = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);
            System.out.printf("读取上限=%d ms，结果=%s，总耗时=%d ms%n", limit, result, elapsed);
        }
    }
}
