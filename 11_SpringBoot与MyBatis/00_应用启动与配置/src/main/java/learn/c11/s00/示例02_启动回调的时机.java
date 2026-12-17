package learn.c11.s00;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.CommandLineRunner;

// 11.00 / 02　根目录执行 sh 脚本/运行.sh 11 00 02。
// 对照主例 应用启动.java，这次只看“启动回调的时机”。
public class 示例02_启动回调的时机 {
    public static void main(String[] args) throws Exception {
        // Boot 完成容器准备后自动调用 CommandLineRunner，
        // 回调在 SpringApplication.run 返回前就执行。
        // 之后显式调用 runner.run 属于又一次调用。
        // 比较启动时自动运行回调和启动后手动调用回调。
        System.out.println("进入 SpringApplication.run 之前");
        try (var app = SpringApplication.run(应用启动.class, "Ada")) {
            System.out.println("run 已返回，下面改用手动调用");
            var runner = app.getBean(CommandLineRunner.class);
            runner.run("Lin");
            System.out.println("容器处于活动状态=" + app.isActive());
        }
    }
}
