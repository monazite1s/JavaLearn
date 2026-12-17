# 00　Java 体系与项目结构

[返回总目录](../README.md) · [下一章　Java 语法差异](../01_Java语法差异速查/README.md)

第一次打开 Java 仓库，先弄清三件事。**谁编译和运行代码？目录和文件各管什么？程序从哪一行开始执行？** 本章只需 JDK 和 Maven，不依赖 Spring 服务、数据库或前端项目。

| 顺序 | 先读讲义 | 再看带注释的源码 | 用什么验证 |
| --- | --- | --- | --- |
| 00 | [Java 平台、版本与开发环境](00_Java平台与开发环境/README.md) | [认识Java.java](00_Java平台与开发环境/src/main/java/learn/c00/s00/认识Java.java) | 看到运行 JDK、编译器与三个类的模块归属 |
| 01 | [一个 Java 文件从源码到运行](01_源码格式与编译运行/README.md) | [程序入口.java](01_源码格式与编译运行/src/main/java/learn/c00/s01/程序入口.java) | 手动编译，传参启动，再反查类签名 |
| 02 | [打开并读懂 Maven 工程](02_Maven项目结构/README.md) | [小节 POM](02_Maven项目结构/pom.xml) · [读取资源.java](02_Maven项目结构/src/main/java/learn/c00/s02/读取资源.java) | 解开 JAR，确认哪些文件随程序发布 |

## 先分清 Java 体系里的层次

```text
写代码             Java 语言 + 标准库 API（Java SE）
                       │
开发工具           JDK 中的 javac 将 .java 编译成 .class 字节码
                       │
运行程序           java 启动 JVM，加载类并执行 main
                       │
构建与交付         Maven 可组织上面的编译、测试，打包出 JAR
```

前端里你可能从 package.json 和构建脚本找入口。这里先看 [根 POM](../pom.xml) 的 modules 和编译目标，再点进 [章 POM](pom.xml) 的小节列表。在小节中找 main、测试和资源。Maven 是构建工具，JVM 执行字节码。把 JDK、Maven、Spring Boot 的版本号写在一起时，三者分别描述开发平台、构建工具和应用框架。

## 打开仓库，先认出一个能运行的项目

本仓库有三层。最外层的 pom.xml 管版本和章节清单，章节里的 pom.xml 管小节清单。**一个有源码的小节才是这里一次编译、测试和运行的单元。** 普通业务项目也可以只用一层。打开 [00.02 的 POM](02_Maven项目结构/pom.xml)，在旁边展开它的目录。

```text
02_Maven项目结构/
├── pom.xml                  构建说明。核对父项目、依赖、启动类
├── src/main/java/           正式源码。包 learn.c00.s02 对应 learn/c00/s02/
├── src/main/resources/      运行时要读取的配置、文本等资源
├── src/test/java/           测试源码。一般沿用被测类的包名
├── src/test/resources/      只在测试时需要的输入
└── target/                  生成的 .class、测试报告和 JAR，可由 Maven 重建
```

一个 [Java 源文件](01_源码格式与编译运行/src/main/java/learn/c00/s01/程序入口.java) 从上往下读，先看 package 确认完整类名，再看 import 引入了哪些短名称，然后找与文件同名的 public 类。命令行应用先从 main 看起，库里的类由调用方使用，未必有 main。import 只解决名称引用，第三方库还需要放到编译和运行的类路径上，项目里通常交给 Maven 处理。

## 框架以后会放在哪里

调用一个 HTTP 接口时，可以沿着下面的路径阅读典型企业项目。前半段和前端熟悉的请求、响应直接相接。

```text
浏览器 fetch → Controller 接收输入 → Service 执行业务规则 → Mapper 执行 SQL → MySQL
浏览器读状态和 JSON ← 响应对象 ← 业务结果 ← 查询结果
```

- **Controller** 把请求参数转换成 Java 对象，决定 HTTP 状态和响应。DTO 是在边界传递数据的对象。
- **Service** 负责业务规则，安排需要一起成功或失败的修改。事务边界常放在这里。
- **Mapper** 负责数据库读写。MyBatis 可以把 SQL 的参数与结果映射到 Java 类型。数据库实体和响应 DTO 可分别设计，避免把内部字段直接发给浏览器。
- **Spring Framework** 管理对象及其依赖，Spring MVC 处理 Web 请求。**Spring Boot** 根据依赖和配置装配常用组件，简化启动。Redis 与消息队列通常在有缓存、异步处理需求时引入。

Controller、Service、Mapper 是职责划分。团队可以按业务模块组织，也可按层组织。Java 编译器不要求每个项目都有这些目录。第 10、11 章再学习实现。

在项目根目录执行 `sh 脚本/运行.sh 00`。完成后尝试解释为什么不用 Maven 也能运行 00.01，以及为什么 00.02 能从 JAR 里读到文本。答案分别在手动编译和资源实验中。

参考 [Dev.java](https://dev.java/learn/) · [Spring Framework](https://spring.io/projects/spring-framework) · [Spring Boot](https://spring.io/projects/spring-boot)
