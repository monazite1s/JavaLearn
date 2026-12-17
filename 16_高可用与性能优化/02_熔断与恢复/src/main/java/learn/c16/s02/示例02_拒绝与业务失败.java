package learn.c16.s02;

import java.util.concurrent.atomic.AtomicInteger;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import static learn.c16.s02.熔断恢复.*;

// 16.02 / 02　根目录执行 sh 脚本/运行.sh 16 02 02。
// 本节的共用定义在 熔断恢复.java。按住 Ctrl 或 ⌘ 点击用到的类型可以查看实现。
public class 示例02_拒绝与业务失败 {
    public static void main(String[] args) throws Exception {
        // 若异常由熔断器在本地抛出，被包装的业务函数不会运行。用 hits 证明请求有没有真的到达下游。

        // opened 用两次失败准备故障状态。
        // 再尝试调用两次，每次都会在执行函数之前抛出 CallNotPermittedException。
        // 观察业务计数保持零，拒绝计数却增加。此处“缓存书名”是演示用的固定降级值，不会连接真实 Redis。
        var breaker = opened();
        var hits = new AtomicInteger();
        for (int i = 1; i <= 2; i++) {
            try {
                breaker.executeSupplier(() -> hits.incrementAndGet());
            } catch (CallNotPermittedException refused) {
                // 未获得许可时客户端本地拒绝，业务函数不会执行。
                System.out.println("02 拒绝=" + i + " 后端调用=" + hits.get()
                        + " 返回=缓存书名");
            }
        }
        System.out.println("02 记录的拒绝=" + breaker.getMetrics().getNumberOfNotPermittedCalls());
    }
}
