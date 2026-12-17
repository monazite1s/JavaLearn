# 线程池与任务失败

> 源码导读 · [本章导航](../README.md) · [整条路线](../../README.md)

先打开 [线程池调度.java](src/main/java/learn/c05/s02/线程池调度.java)，再对照 [线程池调度测试.java](src/test/java/learn/c05/s02/线程池调度测试.java)。在项目根目录执行 `sh 脚本/运行.sh 05 02`。

**一个任务失败或迟迟没有结果，线程池还能接下一单吗？**

## 前置知识与核心概念

先理解 try/finally 和线程中断。把线程池想成一个只有一名工作人员的计算服务，调用方负责派发任务并收取结果。这里故意只开一条工作线程，便于验证它在异常和取消之后能否继续处理请求。

submit 接受能返回结果的 Callable，并立即交回 Future。Future 表示一次提交的结果，可以处于等待、成功、异常完成或取消等状态。调用 get 的线程负责等待，计算本身在池中进行。给 get 设定时限，就可以让调用者决定超出预算后的处理策略。

## 一份任务从提交到结束经过哪些地方？

Runnable 只要求执行动作。Callable<T> 能返回 T 并允许抛出受检异常。调用 submit 交出任务，马上得到 Future<T> 作为结果凭据。任务可能已经开始，也可能排队，启动不依赖 get。拿到凭据以后，可以先提交其它独立工作。

线程池把“执行哪个动作”和“哪条线程来执行”分开。一个工作线程会反复从队列拿任务。若只有一个工人，任务 A 在内部提交 B 后又阻塞等 B，B 就算已经排进队列也没人能跑。增加等待时间不能解决这条循环依赖。

在 calculate 中，12 除以 0 发生在工作线程。它可能在 submit 返回之前或之后发生。Future 记录失败，调用方执行 get 时收到 ExecutionException，用 getCause 追到 ArithmeticException。若连提交都没成功，RejectedExecutionException 可能直接从 submit 抛出，根本没有凭据可取。

get 超时仅结束本次等待。Future.cancel(true) 会尝试中断正在运行的任务，代码仍需要响应中断。shutdown 拒绝新任务并让已收的任务完成，shutdownNow 尝试中断并返回未开始的排队任务。是否已经退出要用 awaitTermination 核实。

### 为什么队列会影响最大线程数

对运行中的 ThreadPoolExecutor，先比较工作线程数与核心数。未达核心数就尝试创建线程。达到核心数后优先入队，入队失败再尝试增员至上限。再失败才进入拒绝策略。关闭与提交竞态时还要重新确认池状态。

无界队列一直能接收任务，最大线程数可能长期不起作用，换来不断增加的等待时间和内存占用。限制容量后必须决定过载时如何反馈。AbortPolicy 直接报错。CallerRunsPolicy 在池未关闭时让提交者自己执行，能减缓提交速度，却也可能拖住处理 HTTP 请求的线程。

[ThreadPoolExecutor](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/concurrent/ThreadPoolExecutor.html) · [Future](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/concurrent/Future.html)

## 代码结构

打开 [线程池调度.java](src/main/java/learn/c05/s02/线程池调度.java)，先读接收已有池的 calculate，再比较自行建池的 divide。failure 提取计算失败的根因。cancelSlow 通过门闩制造一个不会立刻完成的任务，最后在 main 中复用同一个池验证服务仍然可用。

[线程池调度测试.java](src/test/java/learn/c05/s02/线程池调度测试.java) 可单独运行。先预测每一步的值，再对照断言检查自己的判断。

## 独立实验

1. [示例01_顺序执行.java](src/main/java/learn/c05/s02/示例01_顺序执行.java)　单线程池如何安排两个任务？
2. [示例02_拒绝新任务.java](src/main/java/learn/c05/s02/示例02_拒绝新任务.java)　关闭线程池后，已经提交的工作会怎样？
3. [示例03_队列饱和与扩容.java](src/main/java/learn/c05/s02/示例03_队列饱和与扩容.java)　任务三为什么比任务二先开始，任务四为什么连 Future 都拿不到？

从根目录运行 `sh 脚本/运行.sh 05 02 01`，末尾两位是实验号。也可以在 IDE 中直接运行对应的 main。下面用第一个实验演示如何从 Maven 指定入口。

~~~sh
mvn -pl 05_并发与异步/02_线程池与拒绝策略 compile exec:exec -Dlesson.main=learn.c05.s02.示例01_顺序执行
~~~

## 运行步骤与预期结果

在项目根目录使用 JDK 17 和 Maven 执行

~~~sh
mvn -pl 05_并发与异步/02_线程池与拒绝策略 test exec:exec
~~~

1. **拿到值。** 第一次提交用 3 作除数。计算返回 4，Future 保存结果，get 最多等待两秒。这里采用整数除法，可用 5 作除数观察截断。
2. **拿到异常。** 除数换成 0。工作线程中的 ArithmeticException 由 Future 记录，调用方 get 收到 ExecutionException。读取 cause 后打印异常名称。随后提交除以 2 的任务得到 6。
3. **控制等待。** 主线程只等二十毫秒，门闩在 finally 中才会放行。先看到已取消为 false，说明超时只结束了这次等待。主动 cancel(true) 后看到 true，接下来除以 4 得到 3。退出前再确认整个池终止。

## 继续实验　队列饱和与扩容

[示例03_队列饱和与扩容.java](src/main/java/learn/c05/s02/示例03_队列饱和与扩容.java) · [队列饱和与扩容测试.java](src/test/java/learn/c05/s02/队列饱和与扩容测试.java)

从项目根目录运行 `sh 脚本/运行.sh 05 02 03`。

| 提交 | 工作线程数 | 队列中 | 结果 |
| --- | --- | --- | --- |
| 第 1 项 | 1 | 空 | 工人被门闩挡住 |
| 第 2 项 | 1 | 第 2 项 | 等待工人 |
| 第 3 项 | 2 | 第 2 项 | 新工人先执行第 3 项 |
| 第 4 项 | 2 | 第 2 项 | 提交者收到拒绝异常 |

放行前 secondDone 为 false，rejected 为 true。放行后前三项结果相加得到 22。FIFO 只约束进入队列的任务，第三项直接交给新增的工人。

将排队位改为 2 会怎样？第 3 项也先排队，原来的 started 等不到两个人，会按时限退出。要观察新边界，需要把第 4 项也改成 slow，在提交它之后再等两人到位，最后用第 5 项试探拒绝。

## 易错点与反例

捕获了 TimeoutException 就离开，会让占用唯一工作线程的任务继续排队或运行。cancel(true) 可以向正在运行的任务请求中断，能否及时退出仍取决于任务是否响应。本例用可中断的 await，并在 finally 兜底放行。

## 递进练习

1. 在同一个池依次计算 12 除以 5、0、6。提示：按任务捕获异常。验收时输出依次为 2、ArithmeticException、2。
2. 取消后再次调用 get。提示：单独捕获 CancellationException 并检查 isDone。验收时结果已完成且已取消，池仍可返回下一次计算的值。

[官方参考 · 线程池与任务失败](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/concurrent/ExecutorService.html)
