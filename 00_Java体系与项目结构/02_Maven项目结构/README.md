# 00.02　怎样读一个 Maven 项目

[上一节](../01_源码格式与编译运行/README.md) · [本章](../README.md) · [进入语法差异速查](../../01_Java语法差异速查/README.md)

已能用 javac 生成字节码。本节把那条手写命令放回工程里，看看谁负责选择源文件、复制资源、查找测试和打包。

## 在 IDEA 里对着真实文件找

```text
java-learning/
├── pom.xml                           整个工程的父 POM 和聚合入口
├── 公共模块/                         部分数据库和缓存实验才使用
└── 00_Java体系与项目结构/
    ├── pom.xml                       聚合本章 3 个小节
    └── 02_Maven项目结构/
        ├── pom.xml                   本节真正需要的依赖与入口
        ├── src/main/java/learn/c00/s02/读取资源.java
        ├── src/main/resources/课程.txt
        ├── src/test/java/learn/c00/s02/读取资源测试.java
        ├── src/test/resources/测试输入.txt
        └── target/                   构建时生成，可以通过重新构建恢复
            ├── classes/              主字节码和主资源
            ├── test-classes/         测试字节码和测试资源
            ├── surefire-reports/     本次 JUnit 报告
            └── c00-02-project-layout-1.0-SNAPSHOT.jar
```

先打开[根 POM](../../pom.xml)，搜索 modules、properties、dependencyManagement。然后看[章 POM](../pom.xml)和带注释的[小节 POM](pom.xml)。

| Maven 概念 | 在这棵目录树里如何验证 |
| --- | --- |
| 聚合 modules | 从根构建时跟着清单进入子项目。聚合不会让小节自动依赖彼此。 |
| 继承 parent | 小节沿父 POM 继承编译目标和插件设置。继承与聚合是两件事。 |
| 坐标 | groupId、artifactId、version 联合标识构件。目录可以用中文，构件名和目录名可以不同。 |
| 依赖管理与引用 | 父级 BOM 统一一组版本。小节的 dependencies 才选择需要的库。可在本节找到 JUnit，scope 是 test。 |

在 IDEA 中选择根 pom.xml 加载 Maven 项目。展开 src/main/java，包可能显示为一行 learn.c00.s02。它对应三级目录。主类与测试类分别放在两个源码根，测试可调用同包内包级可见的方法。

## 跑一次构建，看哪些东西真的进入 JAR

```sh
sh 脚本/运行.sh 00 02
mvn -am -pl 00_Java体系与项目结构/02_Maven项目结构 package
(
  cd 00_Java体系与项目结构/02_Maven项目结构
  jar tf target/*.jar
  java -cp 'target/*' learn.c00.s02.读取资源
)
```

[读取资源.java](src/main/java/learn/c00/s02/读取资源.java) 两次都应打印 [Java 17](src/main/resources/课程.txt)。第一次位置以 file 开头，第二次以 jar 开头。URL 中中文可能被百分号编码。JAR 清单含 `learn/c00/s02/读取资源.class` 和 `课程.txt`，不含[读取资源测试](src/test/java/learn/c00/s02/读取资源测试.java)与[测试输入.txt](src/test/resources/测试输入.txt)。

Maven 的默认构建生命周期依次经过 compile、test、package、verify 等阶段。执行 package 时通常已运行前面的测试。clean 属于另一套生命周期。这里显式给出入口类，普通 JAR 不保证带 Main-Class 或所有依赖。前一节只用标准库，所以可以直接 javac，本节还让 Maven 准备了资源和 JUnit 测试类路径。

**练习**　把 read 的路径由 `/课程.txt` 改成 `课程.txt`。它将按包路径查找，触发 FileNotFoundException。再观察测试为何可读 `/测试输入.txt`，主 JAR 却没有它。只想变更正式输出，请编辑 src 下的文件，改 target 会在重新构建时丢失。

参考 [Maven 标准目录](https://maven.apache.org/guides/introduction/introduction-to-the-standard-directory-layout.html) · [POM](https://maven.apache.org/guides/introduction/introduction-to-the-pom.html) · [生命周期](https://maven.apache.org/guides/introduction/introduction-to-the-lifecycle.html) · [Java 17 Class](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/lang/Class.html)
