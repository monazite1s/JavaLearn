# Linux 管道

> 源码导读 · [本章导航](../README.md) · [整条路线](../../README.md)

先打开 [管道筛选.java](src/main/java/learn/c08/s03/管道筛选.java)，再对照 [管道筛选测试.java](src/test/java/learn/c08/s03/管道筛选测试.java)。在项目根目录执行 `sh 脚本/运行.sh 08 03`。

**日志里包含 ERROR 的行都应该计入错误总数吗？**

## 前置知识与核心概念

先熟悉字符串判断与流的 filter、count。准备三行日志，其中一行是 INFO 级别，但正文提到了 ERROR。先在纸上标出哪些行是错误级别，再设计能够从日志文本里提取这个指标的命令。

管道将左侧命令的标准输出连接到右侧进程的标准输入。生产者结束并关闭输出后，消费者才能读到流的末尾。这里使用 UTF-8 解码字节，按行识别记录，再按固定前缀过滤。程序把最终数字单独写到标准输出，便于继续接入其他命令。

## 一个管道为什么会一直等，最后又只打印一个数？

标准输入是进程接收的字节流，标准输出交付结果，标准错误可单独记录诊断。Shell 的管道把前一个进程的标准输出连接到后一个进程的标准输入。双方无需把所有数据先存成一个文件。

InputStreamReader 按 UTF-8 把字节转成字符，BufferedReader.lines 按需要提供每行文本。filter 检查行首，count 必须看到整个输入结束才能给出最终总数。交互时只按回车只是结束一行，输入流仍开着。最后一行即使没换行，遇到文件结尾也能被读到。

ERROR timeout 是错误记录，INFO ERROR retried 只是消息里提到错误。采用宽泛 contains 会把两者都算入。若日后日志行首改为时间戳，现有规则就需要按真实字段重新解析，不能继续套用当前前缀。

## 代码结构

打开 [管道筛选.java](src/main/java/learn/c08/s03/管道筛选.java)，先比较 main 中的 contains 与 isError。errors 接受任意字符串流，countInput 把输入字节流转换成按行读取的字符流。没有参数时用内存数据自动演示，只有显式传入 stdin 才读取真实管道。

[管道筛选测试.java](src/test/java/learn/c08/s03/管道筛选测试.java) 可单独运行。先预测每一步的值，再对照断言检查自己的判断。

## 独立实验

1. [示例01_筛选行首.java](src/main/java/learn/c08/s03/示例01_筛选行首.java)　固定前缀如何排除正文中的关键词？
2. [示例02_读取行尾.java](src/main/java/learn/c08/s03/示例02_读取行尾.java)　末行没有换行符时还能读到吗？

在 IDE 中分别运行两个类的 main，或从根目录执行以下命令。将类名换成第二个文件名（去掉 .java）即可运行下一例。

~~~sh
mvn -pl 08_后端开发工具/03_Linux管道 compile exec:exec -Dlesson.main=learn.c08.s03.示例01_筛选行首
~~~

## 运行步骤与预期结果

在项目根目录使用 JDK 17 和 Maven 执行

~~~sh
mvn -pl 08_后端开发工具/03_Linux管道 test exec:exec
~~~

1. **比较规则。** 三行都包含关键词，所以宽松搜索得到 3。只有第一行和最后一行以 ERROR 加空格开头，严格计数是 2。
2. **验证输入。** 将同一份数据组合成字节流，最后一条记录没有额外换行。读到输入结束时仍能收齐最后一行，因此第三步输出 2。
3. **连接真实命令。** 从根目录在 Bash 或 Zsh 中连续执行以下内容。先看上游原文，再分别交给 Java 和 grep，后两者都应输出 2。

~~~sh
sample_logs() {
  printf '%s\n' 'ERROR timeout' 'INFO ERROR retried' 'ERROR disk'
}
sample_logs
sample_logs | java -cp 08_后端开发工具/03_Linux管道/target/classes learn.c08.s03.管道筛选 stdin
sample_logs | grep -c '^ERROR '
unset -f sample_logs
~~~

## 易错点与反例

grep 表达式里的 ^ 限定行首，尾部空格避免把 ERRORS 也当成 ERROR。单独运行带 stdin 参数的程序时，它会等待输入结束。在交互终端可在空行按 Ctrl+D 表示结束。若添加调试日志，应写到标准错误流以免影响下游计数。

## 递进练习

1. 在函数中追加一行 INFO ERROR y 和一行 ERRORS x。提示：重新运行两条管道。验收时两者仍为 2，宽松搜索则会增加。
2. 让级别支持行首空白。提示：Java 使用 stripLeading，grep 使用行首空白字符类。验收时增加一行带前导空格的 ERROR 后总数为 3，INFO 行仍排除。

[官方参考 · Linux 管道](https://www.gnu.org/software/bash/manual/html_node/Pipelines.html)
