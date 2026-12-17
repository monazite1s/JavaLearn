# 00.01　一个 .java 文件怎样变成可以运行的类

[上一节](../00_Java平台与开发环境/README.md) · [本章](../README.md) · [下一节](../02_Maven项目结构/README.md)

先确认有 JDK 17。打开[程序入口.java](src/main/java/learn/c00/s01/程序入口.java)，按文件从上向下认结构，运行时再从 main 跟踪调用。

| 源码中的部分 | 阅读时要问的问题 |
| --- | --- |
| `package learn.c00.s01` | 类的完整名称是什么？包路径从源码根目录之后开始。 |
| `import java.util.Arrays` | 哪个类可在本文件使用短名称？下载第三方包的工作交给构建工具。 |
| `public class 程序入口` | 公开顶层类对应哪个文件？这里是程序入口.java。 |
| 字段、构造器、实例方法 | 什么状态属于对象？哪里初始化？哪个方法会读取它？ |
| `public static void main(String[] args)` | 谁启动程序？第一个参数是怎样传给实例方法的？ |

```sh
sh 脚本/运行.sh 00 01
```

预期先输出 `[]`，再输出 `你好，Java`。同包的[程序入口测试](src/test/java/learn/c00/s01/程序入口测试.java)会分别创建两个实例，确认前缀互不影响。

## 暂时拿掉 Maven，亲自编译一次

在项目根执行。括号里的 cd 只对这组命令生效。

```sh
(
  cd 00_Java体系与项目结构/01_源码格式与编译运行
  javac -encoding UTF-8 --release 17 -d target/手动编译 src/main/java/learn/c00/s01/程序入口.java
  java -cp target/手动编译 learn.c00.s01.程序入口 TypeScript Java
  javap -classpath target/手动编译 -p learn.c00.s01.程序入口
)
```

1. javac 以 UTF-8 读源文件，按 release 17 编译。`-d` 指定输出根目录，其下生成 `learn/c00/s01/程序入口.class`。
2. java 从 `-cp` 指向的目录开始，按完整类名定位字节码。先打印 `[TypeScript, Java]`，再打印 `你好，TypeScript`。参数数组只取首项问候。
3. javap 读取编译产物，能看到 prefix、构造器、greet、main。这能帮助区分保存了源码和重新编译了源码。

**练习**　把 -cp 改成 `target/手动编译/learn` 后重试。完整类名仍从 learn 开始，程序会多找一层 learn，导致找不到主类。恢复正确路径，再只修改前缀而不重新编译，运行的仍是旧字节码。

参考 [Java 17 包和编译单元](https://docs.oracle.com/javase/specs/jls/se17/html/jls-7.html) · [javac](https://docs.oracle.com/en/java/javase/17/docs/specs/man/javac.html) · [java](https://docs.oracle.com/en/java/javase/17/docs/specs/man/java.html)
