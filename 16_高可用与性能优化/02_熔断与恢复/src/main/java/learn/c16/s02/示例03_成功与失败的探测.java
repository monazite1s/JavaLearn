package learn.c16.s02;

import static learn.c16.s02.熔断恢复.*;

// 16.02 / 03　根目录执行 sh 脚本/运行.sh 16 02 03。
// 本节的共用定义在 熔断恢复.java。按住 Ctrl 或 ⌘ 点击用到的类型可以查看实现。
public class 示例03_成功与失败的探测 {
    public static void main(String[] args) throws Exception {
        // 默认配置等待期结束后，下一次尝试获取许可可触发半开。
        // 为了不让测试休眠一分钟，实验显式切换至 HALF_OPEN。
        // 两组分别使用全新实例，一次成功即可恢复，一次失败便再次打开。这里验证状态选择，没有测量等待时间。
        for (boolean healthy : new boolean[]{true, false}) {
            var breaker = opened();
            // 为了复现分支，直接进入半开；这里不测试定时器。
            breaker.transitionToHalfOpenState();
            String before = breaker.getState().name();
            if (healthy) {
                breaker.executeSupplier(() -> "ok");
            } else {
                failedRequest(breaker);
            }
            System.out.println("03 恢复=" + healthy + " " + before + " -> " + breaker.getState());
        }
    }
}
