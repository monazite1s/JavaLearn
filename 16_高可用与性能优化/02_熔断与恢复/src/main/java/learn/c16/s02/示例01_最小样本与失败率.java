package learn.c16.s02;

import static learn.c16.s02.熔断恢复.*;

// 16.02 / 01　根目录执行 sh 脚本/运行.sh 16 02 01。
// 本节的共用定义在 熔断恢复.java。按住 Ctrl 或 ⌘ 点击用到的类型可以查看实现。
public class 示例01_最小样本与失败率 {
    public static void main(String[] args) throws Exception {
        // 第一次请求失败时只有一个样本，尚未满足最低要求。
        // 第二次调用本身成功，调用者能拿到结果，但现在总计一败一胜，失败率刚好等于 50%。
        // 达到阈值后，熔断器进入 OPEN，影响后续请求。
        var breaker = create();
        System.out.println("01 初始=" + breaker.getState());
        failedRequest(breaker);
        System.out.println("01 失败一次=" + breaker.getState()
                + " 样本=" + breaker.getMetrics().getNumberOfBufferedCalls());
        // 这次调用本身成功，但两次请求合计的失败率刚好到达阈值。
        String result = breaker.executeSupplier(() -> "成功");
        System.out.println("01 第二次=" + result + " 失败率=" + breaker.getMetrics().getFailureRate()
                + "% 状态=" + breaker.getState());
    }
}
