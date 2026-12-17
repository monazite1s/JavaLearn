# Docker 运行 Java

> 源码导读 · [本章导航](../README.md) · [整条路线](../../README.md)

先打开 [容器配置.java](src/main/java/learn/c08/s04/容器配置.java)，再对照 [容器配置测试.java](src/test/java/learn/c08/s04/容器配置测试.java)。在项目根目录执行 `sh 脚本/运行.sh 08 04`。

**不重新构建镜像，怎样让同一份 Java 程序向不同的人问好？**

## 前置知识与核心概念

先能区分源文件和编译后的类文件，熟悉终端参数和环境变量。即使没有 Docker，也能先用本地 JVM 做配置对照。容器实验需要已启动的 Docker，并且允许获取基础镜像。这里不发布镜像，不绑定主机端口。

镜像定义可复用的运行环境，容器是从镜像启动的一次运行。构建时 COPY 把编译产物放进镜像，启动时 ENTRYPOINT 指定执行命令。环境变量和追加参数只影响当次进程。名称来自应用自己的优先级判断，这个规则需要在 Java 代码中明确实现。

## 为什么宿主机能运行，换到容器却找不到类？

镜像由构建时取得的文件和配置组成。容器是据此创建的运行实例，有自己的文件系统视图、进程和运行参数。改了宿主机的 target 目录，旧镜像不会自动包含新字节码。先看构建上下文究竟包含什么，再看 COPY 将它放到了哪里。

本例运行镜像只放 Java 17 运行时，编译在外面完成。WORKDIR 选 /app，COPY 把 learn 放到里面，类路径必须从 /app 开始。若误把类路径写成 /app/learn，加载器会继续追加 learn/c08/...，就多了一层目录。

ENTRYPOINT 指定启动命令。传给进程的参数和环境变量谁优先，由本程序的 choose 约定。第一个参数非空白就使用它，否则读 LESSON_NAME，最后由 greeting 决定缺省文案。这个规则可以先在本机测试。没有连接 Docker 引擎时，不能据此断言镜像已成功构建。

## 代码结构

打开 [容器配置.java](src/main/java/learn/c08/s04/容器配置.java)，先看 greeting 如何处理空值，再看 choose 如何选择配置。classLocation 显示入口类实际来自哪里。对照 [Dockerfile](Dockerfile)，找到工作目录 /app、复制路径和数字用户 10001。

[容器配置测试.java](src/test/java/learn/c08/s04/容器配置测试.java) 可单独运行。先预测每一步的值，再对照断言检查自己的判断。

## 独立实验

1. [示例01_读取环境变量.java](src/main/java/learn/c08/s04/示例01_读取环境变量.java)　当前进程是否收到了指定变量？
2. [示例02_核对运行环境.java](src/main/java/learn/c08/s04/示例02_核对运行环境.java)　容器内外的运行时和入口路径有什么区别？

在 IDE 中分别运行两个类的 main，或从根目录执行以下命令。将类名换成第二个文件名（去掉 .java）即可运行下一例。

~~~sh
mvn -pl 08_后端开发工具/04_Docker运行配置 compile exec:exec -Dlesson.main=learn.c08.s04.示例01_读取环境变量
~~~

## 运行步骤与预期结果

在项目根目录使用 JDK 17 和 Maven 执行

~~~sh
mvn -pl 08_后端开发工具/04_Docker运行配置 test exec:exec
~~~

1. **本地运行。** 默认问候为 Hello Java。先用临时环境变量设置 Ada，再附加参数 Lin。看第二行从 Hello Ada 变成 Hello Lin，入口仍从本地 target/classes 加载。

~~~sh
module=08_后端开发工具/04_Docker运行配置
LESSON_NAME=Ada java -cp "$module/target/classes" learn.c08.s04.容器配置
LESSON_NAME=Ada java -cp "$module/target/classes" learn.c08.s04.容器配置 Lin
~~~

2. **构建一次。** 在同一终端继续执行。构建上下文仅为编译后的目录。镜像使用 Java 17 运行时，容器无需编译源码。

~~~sh
image=$(docker build -q -f "$module/Dockerfile" "$module/target/classes") &&
docker run --rm --network none "$image" &&
docker run --rm --network none -e LESSON_NAME=Ada "$image" &&
docker run --rm --network none -e LESSON_NAME=Ada "$image" Lin
~~~

3. **比较容器输出。** 三次的实际问候依次为 Java、Ada 和 Lin。类来源都应包含 /app/learn/c08/s04/容器配置.class，主版本为 17。退出后容器自动删除，镜像和构建缓存仍保留。

## 易错点与反例

Dockerfile 指定的 COPY 源路径相对于构建上下文。把上下文误换为项目根目录就找不到对应的 learn 目录。环境选项要放在镜像标识前，镜像标识后的内容会追加给入口程序作为参数。

## 递进练习

1. 设置只有空格的环境变量。提示：给值加引号。验收时实际输出回退到 Hello Java。
2. 传入 Ada 环境变量和空白命令行参数。提示：对照 choose 的条件。验收时得到 Hello Ada，再换成 Lin 则取参数值。

[官方参考 · Docker 运行 Java](https://docs.docker.com/reference/dockerfile/)
