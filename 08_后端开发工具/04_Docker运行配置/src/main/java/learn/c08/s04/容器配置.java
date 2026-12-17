package learn.c08.s04;

import java.util.*;

// 08.04　同一项配置同时出现在启动参数和环境变量里，程序选哪一个？
// 在项目根目录运行 sh 脚本/运行.sh 08 04。对应断言在 容器配置测试.java。

// 为什么宿主机能运行，换到容器却找不到类？
// 镜像由构建时取得的文件和配置组成。容器是据此创建的运行实例，有自己的文件系统视图、进程和运行参数。
// 改了宿主机的 target 目录，旧镜像不会自动包含新字节码。
// 先看构建上下文究竟包含什么，再看 COPY 将它放到了哪里。
//
// 本例运行镜像只放 Java 17 运行时，编译在外面完成。
// WORKDIR 选 /app，COPY 把 learn 放到里面，类路径必须从 /app 开始。
// 若误把类路径写成 /app/learn，加载器会继续追加 learn/c08/...，就多了一层目录。

// 镜像定义可复用的运行环境，容器是从镜像启动的一次运行。
// 构建时 COPY 把编译产物放进镜像，启动时 ENTRYPOINT 指定执行命令。
// 环境变量和追加参数只影响当次进程。名称来自应用自己的优先级判断，这个规则需要在 Java 代码中明确实现。
/** 不重新构建镜像，怎样让同一份 Java 程序向不同的人问好？ */
public class 容器配置 {
    // 本地运行。默认问候为 Hello Java。先用临时环境变量设置 Ada，再附加参数 Lin。
    // 看第二行从 Hello Ada 变成 Hello Lin，
    // 入口仍从本地 target/classes 加载。
    // 1. 配置缺失和空白都走默认值。
    static String greeting(String name) {
        return "Hello " + (name == null || name.isBlank() ? "Java" : name.strip());
    }

    // ENTRYPOINT 指定启动命令。传给进程的参数和环境变量谁优先，由本程序的 choose 约定。
    // 第一个参数非空白就使用它，否则读 LESSON_NAME，最后由 greeting 决定缺省文案。
    // 这个规则可以先在本机测试。没有连接 Docker 引擎时，不能据此断言镜像已成功构建。
    // 构建一次。参考文件末尾的 docker build 命令。构建上下文仅为编译后的目录。
    // 镜像使用 Java 17 运行时，容器无需编译源码。
    // 2. 命令行参数优先，环境变量次之。不打印无关环境变量。
    static String choose(String[] args, Map<String,String> env) {
        if (args.length > 0 && !args[0].isBlank()) return args[0];
        return env.get("LESSON_NAME");
    }

    // 比较容器输出。三次的预期问候依次为 Java、Ada 和 Lin。
    // 类来源都应包含 /app/learn/c08/s04/容器配置.class，主版本为 17。
    // 退出后容器自动删除，镜像和构建缓存仍保留。
    // 3. 直接检查运行中的类路径，验证 COPY 和 ENTRYPOINT 是否对齐。
    static String classLocation() {
        var url = 容器配置.class.getResource("容器配置.class");
        return java.net.URLDecoder.decode(Objects.requireNonNull(url, "缺少入口字节码")
            .getPath().replace("+", "%2B"), java.nio.charset.StandardCharsets.UTF_8);
    }

    public static void main(String[] args) throws Exception {
        System.out.println("实验1 缺省问候=" + greeting(null));
        String selected = choose(args, System.getenv());
        System.out.println("实验2 实际问候=" + greeting(selected));
        System.out.println("实验3 类来源=" + classLocation());
        System.out.println("  Java 主版本=" + Runtime.version().feature());
    }

    // 命令行对照实验。先运行文件顶部的课程命令，再从项目根目录执行下面的命令。
    // 前三行可在宿主机运行。后面的 Docker 命令需要可用的引擎和基础镜像，容器结果为预期。
    //
    // module=08_后端开发工具/04_Docker运行配置
    // LESSON_NAME=Ada java -cp "$module/target/classes" learn.c08.s04.容器配置
    // LESSON_NAME=Ada java -cp "$module/target/classes" learn.c08.s04.容器配置 Lin
    //
    // image=$(docker build -q -f "$module/Dockerfile" "$module/target/classes") &&
    // docker run --rm --network none "$image" &&
    // docker run --rm --network none -e LESSON_NAME=Ada "$image" &&
    // docker run --rm --network none -e LESSON_NAME=Ada "$image" Lin

    // 自测　设置只有空格的环境变量。可先给值加引号。验收时实际输出回退到 Hello Java。
}
