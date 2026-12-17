# Maven 生命周期

> 源码导读 · [本章导航](../README.md) · [整条路线](../../README.md)

先打开 [字节码定位.java](src/main/java/learn/c08/s01/字节码定位.java)，再对照 [字节码定位测试.java](src/test/java/learn/c08/s01/字节码定位测试.java)。在项目根目录执行 `sh 脚本/运行.sh 08 01`。

**源码编译后去了哪里，为什么同一个类可以从目录和 JAR 启动？**

## 前置知识与核心概念

先确认能在项目根目录运行 mvn 和 java，理解包名、类名与文件路径。这里跟踪一份具体的 字节码定位.java，沿着编译、测试、打包和再次运行的过程核对每一份产物。只需要 JDK 17 和项目现有 Maven 配置。

Maven 的默认生命周期按阶段推进。compile 编译主代码，test 在测试代码编译后运行测试，package 继续生成归档。主类一般进入 target/classes，测试类进入 target/test-classes。普通 JAR 打包主输出目录，归档内按包名保留目录层级。

## Maven 从源码到 JAR 做了哪些工作？

从前端项目类比，POM 同时写项目坐标、依赖和构建规则。groupId、artifactId、version 区分不同制品。父 POM 让子项目继承设置，modules 控制一次构建要收集哪些项目，dependencyManagement 只管理声明依赖时使用的版本等信息，不会把所有依赖自动加入每一节。

在默认生命周期里执行 package 会顺序经过编译、测试编译、单元测试和打包等阶段。Java 源码进入 target/classes，测试进入 target/test-classes。普通 JAR 收录主类和主资源，默认不会把所有依赖、测试或启动类配置自动塞进去。clean 是另一条生命周期。

类加载器从类路径的各个入口查找 learn/c08/s01/字节码定位.class。目录和 JAR 都能提供这个相对位置。资源 URL 从 file 变成 jar 说明来源变化。文件头 cafebabe 只能说明格式符合预期，不能单凭它证明代码版本就是刚刚修改的那一份。

## 代码结构

打开 [字节码定位.java](src/main/java/learn/c08/s01/字节码定位.java)，entry 根据普通类的二进制名称推导相对位置，locate 通过 Class 的资源查找接口读取实际来源，magic 打开资源流并读取头四字节。最后一步不要求资源一定是磁盘上的普通文件。

[字节码定位测试.java](src/test/java/learn/c08/s01/字节码定位测试.java) 可单独运行。先预测每一步的值，再对照断言检查自己的判断。

## 独立实验

1. [示例01_定位资源.java](src/main/java/learn/c08/s01/示例01_定位资源.java)　主代码输出目录包含测试类吗？
2. [示例02_读取字节码版本.java](src/main/java/learn/c08/s01/示例02_读取字节码版本.java)　编译器的目标版本如何在产物中体现？

在 IDE 中分别运行两个类的 main，或从根目录执行以下命令。将类名换成第二个文件名（去掉 .java）即可运行下一例。

~~~sh
mvn -pl 08_后端开发工具/01_Maven构建与打包 compile exec:exec -Dlesson.main=learn.c08.s01.示例01_定位资源
~~~

## 运行步骤与预期结果

在项目根目录使用 JDK 17 和 Maven 执行

~~~sh
mvn -pl 08_后端开发工具/01_Maven构建与打包 test exec:exec
~~~

1. **定位编译结果。** 第一行给出 learn/c08/s01/字节码定位.class。第二行通常是以 file 开头的本地地址，第三行是十六进制 cafebabe。下面先检查两个输出目录。
2. **生成并查看归档。** 在同一终端连续执行以下命令。归档清单中应有 字节码定位.class，测试类只在测试输出目录出现。

~~~sh
module=08_后端开发工具/01_Maven构建与打包
ls "$module"/target/{classes,test-classes}/learn/c08/s01/
mvn -pl "$module" package
jar tf "$module"/target/*.jar | grep 'learn/c08/s01/'
java -cp "$module/target/*" learn.c08.s01.字节码定位
~~~

3. **换来源再执行。** 最后一条命令只把归档加入类路径，再次运行同一入口。观察资源位置变成 jar 开头，感叹号后保留原有相对路径。文件头依然相同。

## 易错点与反例

这里使用 Bash 或 Zsh 的花括号展开。归档命令假设本节只有一个生成的 JAR。如果目录中有多个历史版本，请指定本次打包输出的实际文件。执行 java -jar 还需要清单中声明入口，本例直接给出完整类名。

## 递进练习

1. 检查两个编号示例。提示：对归档清单筛选 示例。验收时两个可执行示例都存在，字节码定位测试 不在其中。
2. 切换回 target/classes 启动。提示：把最后一条命令的星号替换成 classes。验收时来源恢复 file，文件头保持相同。

[官方参考 · Maven 生命周期](https://maven.apache.org/guides/introduction/introduction-to-the-lifecycle.html)
