# 读取 JVM 诊断指标

> 源码导读 · [本章导航](../README.md) · [整条路线](../../README.md)

先打开 [运行指标.java](src/main/java/learn/c06/s03/运行指标.java)，再对照 [运行指标测试.java](src/test/java/learn/c06/s03/运行指标测试.java)。在项目根目录执行 `sh 脚本/运行.sh 06 03`。

**堆使用量突然升高，就足以说明程序存在内存泄漏吗？**

## 前置知识与核心概念

先了解字节与 MiB 的换算以及对象可达性。诊断应用内存时，第一步要确认测量的是哪个进程、哪个内存区域、哪个时间点。这里选取标准管理接口的堆内存快照，避免把系统活动监视器中的整个进程占用误当成 Java 堆。

MemoryUsage 给出已使用量 used、已承诺容量 committed 与定义的上限 max。已使用量可能包含已经不可达但尚未回收的对象。已承诺容量是 JVM 保证可以使用的容量，上限可以未定义。比较同一份快照时，已使用量不会超过已承诺量。

## 一次内存截图能解释一次慢请求吗？

MemoryMXBean 提供当前虚拟机的内存视图。used 是当前使用量，可能包含尚未回收的垃圾。committed 是已保证可供虚拟机使用的量，max 是可能达到的上限，返回 -1 代表未定义。它们与操作系统看到的整个进程占用不是同一个数。

假设 used=60、committed=80、max=120，单位都是 MiB。当前已承诺的空间里还有 20，离上限有 60，中间 40 还没有承诺。下次采样 used 变成 45，差值 -15 只说明两次采样之间净减少了 15，期间仍可能分配了大量短命对象。

判断慢请求还需要看同一时间窗里的请求量、延迟、各收集器的累计次数与耗时差，以及线程栈。计数器无定义时可能给 -1，不能拿它做差。若耗时飙升时大量线程卡在同一监视器，应该先找持有者，盲目加堆无助于释放那把锁。

## 代码结构

打开 [运行指标.java](src/main/java/learn/c06/s03/运行指标.java)，在 main 中找到两次 getHeapMemoryUsage，标出数组分配所在的位置。usage 负责格式化未定义的上限，available 计算已承诺范围内的余量，delta 则比较不同时间点。

[运行指标测试.java](src/test/java/learn/c06/s03/运行指标测试.java) 可单独运行。先预测每一步的值，再对照断言检查自己的判断。

## 独立实验

1. [示例01_堆与非堆.java](src/main/java/learn/c06/s03/示例01_堆与非堆.java)　同一个进程能读出哪些内存区域？
2. [示例02_收集器计数.java](src/main/java/learn/c06/s03/示例02_收集器计数.java)　如何查看当前 JVM 报告的回收次数？
3. [示例03_寻找锁的持有者.java](src/main/java/learn/c06/s03/示例03_寻找锁的持有者.java)　线程在等待哪把锁，哪条线程正持有它？

从根目录运行 `sh 脚本/运行.sh 06 03 01`，末尾两位是实验号。也可以在 IDE 中直接运行对应的 main。下面用第一个实验演示如何从 Maven 指定入口。

~~~sh
mvn -pl 06_JVM与故障诊断/03_JVM诊断指标 compile exec:exec -Dlesson.main=learn.c06.s03.示例01_堆与非堆
~~~

## 运行步骤与预期结果

在项目根目录使用 JDK 17 和 Maven 执行

~~~sh
mvn -pl 06_JVM与故障诊断/03_JVM诊断指标 test exec:exec
~~~

1. **定位进程。** exec:exec 会启动独立的 Java 进程。打印的 PID 属于示例 JVM，Maven 在另一个进程运行。每次启动 PID 与堆初值都可能变化。
2. **核对同一时刻。** 若已使用 7 字节、已承诺 10 字节、上限 20 字节，承诺容量内还有 3 字节。测试用这组人为构造的数值验证公式。运行时读到的是更大的真实数值。
3. **跨时刻比较。** 创建一个负载大小为 1 MiB 的数组，再读一次堆快照。最后使用可达性屏障，让数组在采样期间仍然存活。两次已用量之差可能为正、零甚至为负。

## 继续实验　寻找锁的持有者

[示例03_寻找锁的持有者.java](src/main/java/learn/c06/s03/示例03_寻找锁的持有者.java) · [寻找锁的持有者测试.java](src/test/java/learn/c06/s03/寻找锁的持有者测试.java)

从项目根目录运行 `sh 脚本/运行.sh 06 03 03`。

先看 state=BLOCKED 和 callerOwnsLock=true，再看 finished=true。前两项取自释放锁之前的快照，最后一项来自 join 之后。两者能同时成立。若能取到堆栈，本机通常显示 enter。栈帧是否提供取决于虚拟机实现，测试只约束状态、锁持有者和最终退出。

[ThreadInfo](https://docs.oracle.com/en/java/javase/17/docs/api/java.management/java/lang/management/ThreadInfo.html) · [ThreadMXBean](https://docs.oracle.com/en/java/javase/17/docs/api/java.management/java/lang/management/ThreadMXBean.html)

## 易错点与反例

采样更新粒度、打印造成的额外分配、期间发生的回收都会影响差值。不能把差值当作对象精确大小，也不能凭一次增长断定泄漏。应在相似负载下连续观察回收后的基线，需要时再检查保留对象的引用链。

## 递进练习

1. 增加一行以 MiB 显示 committed。提示：使用浮点数除以 1024 两次。验收时 1572864 字节显示 1.5 MiB。
2. 构造上限未定义且已承诺量恰好用完的快照。提示：令 used 和 committed 相等。验收时余量为 0，usage 保留 unknown，不进行百分比除法。

[官方参考 · 读取 JVM 诊断指标](https://docs.oracle.com/en/java/javase/17/docs/api/java.management/java/lang/management/MemoryUsage.html)
