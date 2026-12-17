# 并发集合计数

> 源码导读 · [本章导航](../README.md) · [整条路线](../../README.md)

先打开 [并发计数.java](src/main/java/learn/c05/s03/并发计数.java)，再对照 [并发计数测试.java](src/test/java/learn/c05/s03/并发计数测试.java)。在项目根目录执行 `sh 脚本/运行.sh 05 03`。

**用了线程安全的 Map，为什么两次加一还可能只得到一？**

## 前置知识与核心概念

先熟悉 Map 的键值关系、方法引用和线程池。设想两个收银台同时登记一杯茶，每次操作都是按品名把销量加一。正确结果既要区分不同商品，也要保证同一个商品的两笔交易都被保留。

ConcurrentHashMap 可以安全地处理并发访问。一次 get 和一次 put 各自有并发保证，两次调用之间仍允许其他线程插入。merge 将读取、合并和写回组合为对同一个键的原子更新。传入 Integer::sum 指定旧值和新增值相遇时的计算规则。

## 线程安全到底保证到哪一步？

先圈出一次业务操作需要读写的范围。ConcurrentHashMap 能安全地处理一次 get 或一次 put，两个调用之间允许别的线程执行。不要把单个方法的保证扩大成整个方法调用序列的保证。

对 tea 的第一次加一，getOrDefault 返回 0 且不写入。A、B 同时拿到旧值后，各自 put(tea, 1)，第二次只是覆盖。即使每一次 get 和 put 都按计划完成，加法仍然丢失。屏障确保两份旧值都已读完，所以无须靠反复运行碰运气。

merge(tea, 1, Integer::sum) 把判断与更新放入对该键的一次原子操作。若没有旧值，直接把 1 放进去。若已有 1，才调用 sum(1, 1) 得到 2。重映射函数返回 null 会删除这个映射。计算时避免慢网络调用，更新可能阻塞其他写入。

一个键的更新不会自动给另一键提供事务。要把甲的余额移到乙，两个 merge 中间仍能被看见。即便并发迭代没有抛异常，也不表示看到了同一瞬间的全表快照。这里先等待两个 Future 完成，再核对总数。

### 根据原子操作的边界选工具

首次登记才写入可用 putIfAbsent。只想删除自己看到的那一版可用 remove(key, expectedValue)。想在缺失时计算值可用 computeIfAbsent，计算要短，返回 null 不会建立映射。要限制生产与消费速度之差，可以换成有容量的 BlockingQueue。它解决的是工作移交和等待，与按键更新不同。

[Java 17 ConcurrentHashMap](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/concurrent/ConcurrentHashMap.html) · [BlockingQueue](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/concurrent/BlockingQueue.html)

## 代码结构

打开 [并发计数.java](src/main/java/learn/c05/s03/并发计数.java)，从 count 看常见的词频写法，再跟进 compare 的两个分支。两条路径共用同一个线程池配置和屏障位置，唯一改变的是更新策略。测试额外用一千个相同词检查最终总数。

[并发计数测试.java](src/test/java/learn/c05/s03/并发计数测试.java) 可单独运行。先预测每一步的值，再对照断言检查自己的判断。

## 独立实验

1. [示例01_首次插入.java](src/main/java/learn/c05/s03/示例01_首次插入.java)　merge 遇到空键位会调用合并函数吗？
2. [示例02_条件删除.java](src/main/java/learn/c05/s03/示例02_条件删除.java)　旧请求能否删除已经更新的条目？
3. [示例03_有界队列与背压.java](src/main/java/learn/c05/s03/示例03_有界队列与背压.java)　队满时 offer 会帮你保留 B 吗？若换成 put，同一个线程还能执行后面的消费吗？

从根目录运行 `sh 脚本/运行.sh 05 03 01`，末尾两位是实验号。也可以在 IDE 中直接运行对应的 main。下面用第一个实验演示如何从 Maven 指定入口。

~~~sh
mvn -pl 05_并发与异步/03_并发集合 compile exec:exec -Dlesson.main=learn.c05.s03.示例01_首次插入
~~~

## 运行步骤与预期结果

在项目根目录使用 JDK 17 和 Maven 执行

~~~sh
mvn -pl 05_并发与异步/03_并发集合 test exec:exec
~~~

1. **看清第一次插入。** 输入 tea、tea、milk，首次遇到每个键写入 1，第二次遇到 tea 把旧值 1 与传入值 1 相加。输出 {milk=1, tea=2}。打印前用 TreeMap 排序，便于逐项核对。
2. **制造丢失更新。** 两个任务先取快照。因为都要等到对方读完，快照必定都是 0。各自算出 1，后写覆盖先写，所以最终只有 1。这里每一次 put 都执行成功了。
3. **替换更新方式。** 快照仍然是两个 0，merge 忽略快照，第二次进入时用容器内已经更新的 1 求和，因此结果为 2。两次 get 都等待完成之后才汇总。

## 继续实验　有界队列与背压

[示例03_有界队列与背压.java](src/main/java/learn/c05/s03/示例03_有界队列与背压.java) · [有界队列与背压测试.java](src/test/java/learn/c05/s03/有界队列与背压测试.java)

从项目根目录运行 `sh 脚本/运行.sh 05 03 03`。

预期依次是 true、true、A、true、B。队列满时的失败是生产者能观察到的反馈。若忽略 offer 返回值，B 在第一次尝试后便会丢失。要给调用方明确的拒绝、重试或持久化方案。这份内存队列无法保证进程重启后恢复消息。

## 易错点与反例

并行流是否真的使用多条线程受运行环境影响。危险分支用两个明确提交的任务和屏障来保证交错。还要注意，单键原子性无法保证同时读到多个键的一致快照，例如转账时不能靠两次 merge 保证整体原子。

## 递进练习

1. 把每笔增量改成 3。提示：两条分支同步调整增量。验收时覆盖得到 3，原子合并得到 6。
2. 模拟两个收银台各卖一杯茶和两杯牛奶。提示：按键分别 merge，等两个 Future 完成后求和。验收时 tea 为 2，milk 为 4，合计 6。

[官方参考 · 并发集合计数](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/concurrent/ConcurrentHashMap.html)
