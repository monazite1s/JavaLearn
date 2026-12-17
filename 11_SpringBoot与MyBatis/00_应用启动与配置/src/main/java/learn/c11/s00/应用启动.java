package learn.c11.s00;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;

// 11.00　SpringApplication.run 返回前，谁先拿到了命令行参数？
// 在项目根目录运行 sh 脚本/运行.sh 11 00。对应断言在 应用启动测试.java。

// 启动类上一个注解，容器到底得到了哪些线索？
// Spring 负责对象装配，Boot 在它之上提供启动流程、外部配置和条件化的默认装配。
// @SpringBootApplication 集中了配置类、组件扫描与自动配置的入口。
// 默认组件扫描从启动类所在包向下寻找组件。把类移到旁边的包，即使还在同一个 Maven 模块，
// 也可能扫不到它。
//
// 自动配置根据类路径、属性以及已有 Bean 等条件决定哪些定义应生效。
// starter 让相关依赖一起进来，条件匹配后容器才会创建对应对象。
// 排查缺失组件时，先分清它应该由自己的扫描、显式 @Bean 还是某个自动配置提供。
//
// CommandLineRunner 是启动期间由 Boot 调用的 Bean。
// runner() 交给容器的是一个回调，回调真正执行时收到原始参数。
// DefaultApplicationArguments 分开选项和位置参数，避免把
// --lang=zh 当成人名。普通 greet 只处理字符串，所以可以脱离 Spring 直接测试。
// 若回调自身抛错，启动也可能失败。

@SpringBootApplication
public class 应用启动 {
    static String greet(String... args) {
        return "Hello " + (args.length == 0 || args[0].isBlank() ? "Java" : args[0]);
    }

    // 再把目光移到 runner。这个工厂方法返回的是一段能在将来执行的逻辑。
    // 容器创建 Bean 时先得到这个对象，此时还没有向任何人打招呼。真正执行回调时，收到的是原始字符串数组。
    // DefaultApplicationArguments 把双连字符开头的选项和普通位置参数分组，
    // getNonOptionArgs 取出后者，再把列表转回数组喂给 greet。
    // 这里的 lang 只示范分组，问候语还没有做翻译。
    @Bean
    CommandLineRunner runner() {
        // 容器负责调用这个回调。
        return args -> {
            // 当容器准备好后，Boot 找到 CommandLineRunner 并调用 run。
            // 等 SpringApplication.run 返回给 main 时，启动阶段的问候已经打印。
            // 接下来按类型取出同一个对象，改用 Lin 手动执行，不会重新建立容器。
            // 选项与人名分开，避免把 --lang=zh 当成需要问候的人。
            var parsed = new org.springframework.boot.DefaultApplicationArguments(args);
            var names = parsed.getNonOptionArgs();
            System.out.println("实验 回调收到位置参数=" + names);
            System.out.println(greet(names.toArray(String[]::new)));
        };
    }

    // main 先直接调用普通函数。这两行在框架启动之前就有输出，证明计算结果不需要容器。
    public static void main(String[] args) throws Exception {
        // 先调普通函数，再让 Boot 在容器启动时自动运行回调。
        System.out.println("实验 普通函数无参数=" + greet());
        System.out.println("实验 普通函数有姓名=" + greet("Ada"));
        System.out.println("实验 准备启动，原始参数=" + java.util.Arrays.toString(args));

        // SpringApplication.run 根据启动类创建应用上下文。
        // @SpringBootApplication 让这份类提供配置、开启组件扫描和自动配置。
        // 运行环境会影响自动配置选择，这个命令行程序无需监听端口。
        try (var context = SpringApplication.run(应用启动.class, args)) {
            // run 返回时，启动回调已经执行完毕。
            var runner = context.getBean(CommandLineRunner.class);
            System.out.println("实验 已启动，按名称取得同一回调=" + (runner == context.getBean("runner")));
            runner.run("--lang=zh", "Lin");
        }
    }

    // 自测　在第一个编号示例中只传语言选项。
    // 位置参数列表应为空，将其转成数组传给 greet 后得到 Hello Java。
}
