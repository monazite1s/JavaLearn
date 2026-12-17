# 00.00　Java 平台与开发环境

[本章](../README.md) · [下一节](../01_源码格式与编译运行/README.md)

会在终端执行命令即可。先看这些名词各回答什么问题，再用[认识Java.java](src/main/java/learn/c00/s00/认识Java.java)读出当前进程的真实环境。

| 问题 | 名词和区别 |
| --- | --- |
| 用什么写 | Java 语言规定类型、类、方法、异常等语法和语义。Java 与 JavaScript 是不同的语言。 |
| 可以调用哪些通用能力 | Java SE 定义基础平台，常用标准 API 包括字符串、集合、文件、并发和 JDBC。 |
| 为什么有 ME、EE | Java ME 面向资源受限设备。Java EE 的后继 Jakarta EE 定义企业应用规范，例如 Servlet、持久化和校验。它们面向不同用途，名称不表示 JDK 版本高低。 |
| 谁提供编译和调试工具 | JDK 是开发工具包。OpenJDK 是开源实现项目，不同发行方可据此提供 JDK。项目选用 Java 17，表示以 17 作为编译和运行基线。 |
| 谁执行程序 | JVM 是执行字节码的虚拟机，可解释执行，也可通过 JIT 把热点代码编译成本机指令。JRE 泛指运行程序所需的 JVM、类库等环境。完整 JDK 17 已能运行程序。 |
| 为什么还需要构建工具 | Maven 读 pom.xml，解析依赖、调用编译器、组织测试和打包。IDEA 是编辑、导航和调试工具。 |

拿 TS 做一次有限的对照。常见前端构建把 TS 转成 JS，由浏览器或 Node 执行。这里的 javac 生成 .class，JVM 加载字节码。Java 类在运行时仍能被查询，所以可以直接问 String 属于哪个模块。Node 提供了引擎之外的大量运行库，不能把它和 JVM 每一层一一对应。

## 跟着一个文件读项目格式

在本节目录找 `pom.xml`，再展开 `src/main/java/learn/c00/s00/认识Java.java`。`src/main/java` 是源码根，往下的路径对应包名 `learn.c00.s00`，文件里声明 `public class 认识Java`。包名和类名合在一起就是启动时使用的 `learn.c00.s00.认识Java`。

构建后，这个类会出现在 `target/classes/learn/c00/s00/认识Java.class`。同包的测试放在 `src/test/java`，编译后进入 `target/test-classes`。下一节手动把这条路径走一遍，再到 [00.02](../02_Maven项目结构/README.md) 对照完整目录、资源、依赖和打包结果。

## 终端和 IDEA 到底用了哪套 JDK

```sh
java -version
javac -version
mvn -v
sh 脚本/运行.sh 00 00
```

前三条分别查看启动器、编译器和运行 Maven 的 JDK。最后一条会编译本节、执行[测试](src/test/java/learn/c00/s00/认识Java测试.java)，再运行 main。本机 JDK 17.0.21.1、Maven 3.10.2。目录、虚拟机名称与补丁号随环境变化。

```text
有系统编译器 = true
String → java.base
Connection → java.sql
认识Java → 未命名
```

这里还有三个容易混淆的词。`java.sql` 作为 JDK 模块组织一组 API，`learn.c00.s00` 作为包组织类名，当前小节作为 Maven 模块有独立的 pom.xml。这个工程没有 module-info.java，应用类走普通类路径，所以打印“未命名”。

**排错**　如果 IDEA 同时标红 String、System，先检查项目结构中的项目 SDK 是否指向已有 JDK 17，再核对模块继承的 SDK。只有 JUnit 或 Spring 类标红时，再看文件所在的源码根、依赖作用域和 Maven 是否重新加载。编译器选项 release 17 不会替你安装或选择 IDEA 的 SDK。

**练习**　将 String.class 换成 java.util.List.class，预测仍是 java.base。再换成 java.net.http.HttpClient.class，预期 java.net.http。这里只读取类型信息，不会发送请求。

参考 [Dev.java 入门](https://dev.java/learn/getting-started/) · [OpenJDK](https://openjdk.org/) · [JDK 17 文档](https://docs.oracle.com/en/java/javase/17/docs/index.html) · [Jakarta EE](https://jakarta.ee/about/jakarta-ee/)
