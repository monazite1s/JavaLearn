# Spring Boot 快速启动

> 源码导读 · [本章导航](../README.md) · [整条路线](../../README.md)

先打开 [应用启动.java](src/main/java/learn/c11/s00/应用启动.java)，再对照 [应用启动测试.java](src/test/java/learn/c11/s00/应用启动测试.java)。在项目根目录执行 `sh 脚本/运行.sh 11 00`。

前置知识包括 Java 入口参数、可变参数、lambda 和容器中的 Bean。假设命令行收到 `--lang=zh Ada`，直接拿第一个字符串当姓名就会问候一个选项。这个小程序把解析参数和生成问候拆开，让你看清究竟是谁、在什么时候调用了业务代码。

## 启动类上一个注解，容器到底得到了哪些线索？

Spring 负责对象装配，Boot 在它之上提供启动流程、外部配置和条件化的默认装配。@SpringBootApplication 集中了配置类、组件扫描与自动配置的入口。默认组件扫描从启动类所在包向下寻找组件。把类移到旁边的包，即使还在同一个 Maven 模块，也可能扫不到它。

自动配置根据类路径、属性以及已有 Bean 等条件决定哪些定义应生效。starter 让相关依赖一起进来，条件匹配后容器才会创建对应对象。排查缺失组件时，先分清它应该由自己的扫描、显式 @Bean 还是某个自动配置提供。

CommandLineRunner 是启动期间由 Boot 调用的 Bean。runner() 交给容器的是一个回调，回调真正执行时收到原始参数。DefaultApplicationArguments 分开选项和位置参数，避免把 --lang=zh 当成人名。普通 greet 只处理字符串，所以可以脱离 Spring 直接测试。若回调自身抛错，启动也可能失败。

## 分步运行编号源码

用 IDE 打开根 Maven 工程，按顺序点击下列文件中 main 旁的运行按钮。也可在根目录逐条执行对应命令，最后再运行综合案例。

1. [示例01_启动参数分组.java](src/main/java/learn/c11/s00/示例01_启动参数分组.java)　对照原始数组，把选项和位置参数分开。
2. [示例02_启动回调的时机.java](src/main/java/learn/c11/s00/示例02_启动回调的时机.java)　比较启动时自动运行回调和启动后手动调用回调。

```sh
mvn -pl 11_SpringBoot与MyBatis/00_应用启动与配置 compile exec:exec -Dlesson.main=learn.c11.s00.示例01_启动参数分组
mvn -pl 11_SpringBoot与MyBatis/00_应用启动与配置 compile exec:exec -Dlesson.main=learn.c11.s00.示例02_启动回调的时机
```

## 先把普通函数写明白

在 [应用启动.java](src/main/java/learn/c11/s00/应用启动.java) 里暂时跳过所有注解，先算 greet() 和 greet("Ada")。形参 String... 在方法内部就是数组。没有参数时数组长度为零，逻辑或会跳过后面的下标访问，得到默认称呼 Java。若传入空格，则由 isBlank 接手。给两个名字时只会取第一个，这是本例约定的业务规则。可变参数允许传多个值，并不会自动遍历它们。

再把目光移到 runner。这个工厂方法返回的是一段能在将来执行的逻辑。容器创建 Bean 时先得到这个对象，此时还没有向任何人打招呼。真正执行回调时，收到的是原始字符串数组。DefaultApplicationArguments 把双连字符开头的选项和普通位置参数分组，getNonOptionArgs 取出后者，再把列表转回数组喂给 greet。这里的 lang 只示范分组，问候语还没有做翻译。

## 沿着启动顺序读代码

1. main 先直接调用普通函数。这两行在框架启动之前就有输出，证明计算结果不需要容器。
2. SpringApplication.run 根据启动类创建应用上下文。@SpringBootApplication 让这份类提供配置、开启组件扫描和自动配置。运行环境会影响自动配置选择，这个命令行程序无需监听端口。
3. 当容器准备好后，Boot 找到 CommandLineRunner 并调用 run。等 SpringApplication.run 返回给 main 时，启动阶段的问候已经打印。接下来按类型取出同一个对象，改用 Lin 手动执行，不会重新建立容器。

## 运行与预期结果

在 java-learning 根目录使用 JDK 17 和 Maven 执行

```sh
mvn -pl 11_SpringBoot与MyBatis/00_应用启动与配置 test exec:exec
```

测试阶段也启动一次应用，因此观察综合案例时从「实验 普通函数无参数」开始读。先得到 Hello Java 和 Hello Ada。未额外传参时，启动回调收到空列表并打印 Hello Java。按名称与按类型取得的实例相同，最后一次回调只收到位置参数 Lin，输出 Hello Lin。[应用启动测试.java](src/test/java/learn/c11/s00/应用启动测试.java) 分开核对纯函数、多个姓名和真实容器的参数分组。若把回调写在普通方法里却没登记为 Bean，容器启动时就不会自动找到它。

## 练习与验收

1. 在第一个编号示例中只传语言选项。位置参数列表应为空，将其转成数组传给 greet 后得到 Hello Java。
2. 改写回调，让它依次问候所有位置参数。输入两个姓名和一个选项应只出现两行姓名问候，完全没有姓名时仍能回退到 Hello Java。

[官方参考 · Spring Boot 快速启动](https://docs.spring.io/spring-boot/reference/features/spring-application.html)
