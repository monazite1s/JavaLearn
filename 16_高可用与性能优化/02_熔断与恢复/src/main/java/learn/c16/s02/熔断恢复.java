package learn.c16.s02;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import java.time.Duration;

// 16.02　失败率达到阈值后，调用方还能得到响应，后端方法是否真的执行了？
// 在项目根目录运行 sh 脚本/运行.sh 16 02。对应断言在 熔断恢复测试.java。

// 失败一次就该熔断吗，恢复后又凭什么放开？
// 熔断器维护对某个依赖的近期调用样本。CLOSED 表示允许通过，OPEN 表示暂时拒绝，
// HALF_OPEN 只放少量探测。这些名称沿用电路开关习惯，闭合时电流才通过。
// 熔断器本身不提供线程池隔离，也不能替代网络超时。

// 先把熔断器想成一条电路。CLOSED 表示电路闭合，允许请求进入。OPEN 表示断开，本地拒绝请求。
// HALF_OPEN 只允许有限次数的探测，以便判断是否恢复。在代码中找到 create，
// 逐个核对窗口大小 2、最小样本数 2、失败率阈值 50%、打开等待时间 1 分钟和半开许可数 1。
public class 熔断恢复 {
    // 这些极小的样本量便于教学，真实服务需要结合调用量、错误类型和允许的恢复时间设定。
    // 配置里的样本数和上一节每秒额度含义不同。成功调用也会进入统计窗口。
    static CircuitBreaker create() {
        // 窗口存两次调用，最少也要两次才评估失败率。第一次即使失败也样本不足。
        // 若第二次成功，失败率是 1/2，恰好达到 50% 阈值，仍会打开。
        // 接下来请求可能直接在本地被拒绝，后端方法没有执行，不能把这次拒绝当成另一次远端异常。
        var config = CircuitBreakerConfig.custom()
                .slidingWindowSize(2)
                .minimumNumberOfCalls(2)
                .failureRateThreshold(50)
                .waitDurationInOpenState(Duration.ofMinutes(1))
                .permittedNumberOfCallsInHalfOpenState(1)
                .build();
        return CircuitBreaker.of("catalog", config);
    }

    // 如果把业务异常在被保护的函数内部吞掉并返回普通字符串，熔断器可能把它统计成成功。
    // 示例的 catch 写在 executeRunnable 外层，确保失败先被记录。
    // 也不要给每次请求都重新创建熔断器，否则样本无法积累。
    static CircuitBreaker opened() {
        var breaker = create();
        failedRequest(breaker);
        failedRequest(breaker);
        return breaker;
    }

    static void failedRequest(CircuitBreaker breaker) {
        try {
            breaker.executeRunnable(() -> {
                throw new IllegalStateException("模拟上游故障");
            });
        } catch (IllegalStateException expected) {
            // 业务异常已由熔断器计入窗口，演示继续观察状态。
        }
    }

    static String demo() {
        var breaker = create();
        failedRequest(breaker);
        breaker.executeSupplier(() -> "ok");
        String path = breaker.getState().name();
        // 这里配置等待一分钟，但为使实验可重复，直接切到半开状态。
        // 只允许一个探测请求，成功时回到关闭，失败时重新打开。
        // 这个过程验证了状态转移，没有等待真实的一分钟，也没有证明外部服务已永久恢复。
        breaker.transitionToHalfOpenState();
        path += " -> " + breaker.getState();
        breaker.executeSupplier(() -> "ok");
        return path + " -> " + breaker.getState();
    }

    public static void main(String[] args) throws Exception {
        示例01_最小样本与失败率.main(args);
        示例02_拒绝与业务失败.main(args);
        示例03_成功与失败的探测.main(args);
    }

    // 自测　先成功再失败。检查两次之后的状态和失败率，再尝试第三次，预期业务函数不会运行。
}
