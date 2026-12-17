package learn.c16.s01;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import static learn.c16.s01.限流降级.*;

// 16.01 / 02　根目录执行 sh 脚本/运行.sh 16 01 02。
// 本节的共用定义在 限流降级.java。按住 Ctrl 或 ⌘ 点击用到的类型可以查看实现。
public class 示例02_跨秒突发 {
    public static void main(String[] args) throws Exception {
        // 将时钟固定在 999 和 1000。两组只差一毫秒，但整数除法让它们属于两个不同窗口。
        // 这里要数实际回源次数，单看返回文本无法发现瞬时峰值。

        // 998、999 属于第 0 秒，1000、1001 属于第 1 秒。四次请求在相邻的几毫秒都被允许。
        // 固定窗口保证每个对齐的整秒最多两次，却不保证任意连续一秒都只有两次。
        // 更加平滑的流量控制可以继续研究滑动窗口或令牌桶。
        var clock = new AtomicLong();
        var loads = new AtomicInteger();
        var query = new Query(clock::get);
        for (long time : new long[]{998, 999, 1000, 1001, 1002}) {
            clock.set(time);
            // 紧挨边界的几毫秒横跨两个独立的额度池。
            String response = query.read(() -> "v" + loads.incrementAndGet());
            System.out.println("02 毫秒=" + time + " 窗口=" + (time / 1000) + " 返回=" + response);
        }
    }
}
