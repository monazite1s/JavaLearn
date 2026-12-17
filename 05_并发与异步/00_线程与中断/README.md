# 创建与等待线程

> 源码导读 · [本章导航](../README.md) · [整条路线](../../README.md)

先打开 [线程等待.java](src/main/java/learn/c05/s00/线程等待.java)，再对照 [线程等待测试.java](src/test/java/learn/c05/s00/线程等待测试.java)。在项目根目录执行 `sh 脚本/运行.sh 05 00`。

**直接调用 run 能把工作交给另一个线程吗？**

## 前置知识与核心概念

先确认自己会用 Lambda 表示一个任务，能读懂数组元素赋值与 try/finally。这里的任务很小，只是删掉字符串两端的空白。刻意让计算简单，可以把注意力放到谁在写结果、何时允许读取这两个问题上。

Thread 对象描述线程，构造对象时传入的 Runnable 描述工作。普通方法调用沿当前线程的调用栈继续执行。start 会请求 JVM 启动另一条执行路径，调用方可以继续往下走。join 让调用方等待目标线程结束。带时间参数时，还要区分正常结束和等待预算用完。

## 一个线程到底拥有和共享了什么？

运行一次 java 通常启动一个 JVM 进程。进程有自己的地址空间。线程是进程里推进指令的执行路径，每条线程有自己的方法调用栈。两个线程里同名的局部变量各有一份，但如果它们指向同一个数组，两边改的是同一份元素。能被另一线程拿到的引用才是分析共享的起点。

把 Runnable 看作一份动作，把 Thread 看作执行动作的人。new Thread 只把二者关联起来。直接调用 run，当前线程的栈上多一层方法调用。调用 start，新线程获得独立的执行路径，调度器决定它什么时候运行。start 返回并不表示任务已经完成，同一个 Thread 实例也不能启动两次。

看 run(String) 里的数组。Lambda 捕获的 result 变量必须保持引用不被重新赋值，result[0] 却可以写。worker 写入后，主线程需要确认它已经结束，才能依靠线程终止的可见性保证读取数组。join(3000) 到时也能返回，所以 finish 还要检查 isAlive。

中断是协作协议。interrupt 请求对方注意，中断敏感的等待可能抛 InterruptedException 并清除中断标志。能向上传递时直接 throws。若当前是不能抛受检异常的 Runnable，就在清理后恢复标志并退出。吞掉异常再继续循环会让调用者以为已取消，实际仍在做事。

### 用六种状态读线程转储

| 状态 | 从哪一步进来 | 下一步可能发生什么 |
| --- | --- | --- |
| NEW | 刚 new Thread | 调用 start |
| RUNNABLE | 已启动，正在运行或等待 CPU 等 | 计算、等待或退出 |
| BLOCKED | 争用 synchronized 的监视器 | 获得监视器后继续 |
| WAITING | 无期限 join、Object.wait 等 | 目标结束、通知或中断 |
| TIMED_WAITING | sleep、带时限的 join 等 | 时间到、条件满足或中断 |
| TERMINATED | run 已返回或未捕获异常使它结束 | 实例不能再次 start |

sleep 暂停当前线程且不会释放手里已有的监视器。Object.wait 必须持有对应监视器，等待时释放该监视器，返回前重新取得它。即使被唤醒也要在 while 里重新检查条件。join 等的是指定线程结束。状态是一次取样，不能用检查状态代替同步机制。

[Thread.State](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/lang/Thread.State.html) · [Object.wait](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/lang/Object.html)

## 代码结构

打开 [线程等待.java](src/main/java/learn/c05/s00/线程等待.java)，从 executor 的两个分支开始。顺着 run 找到 finish，注意这里的静态 run(String) 是课程自定义方法，内部仍然调用 start。最后看 stillRunning 如何利用一次性门闩安排先后关系。

[线程等待测试.java](src/test/java/learn/c05/s00/线程等待测试.java) 可单独运行。先预测每一步的值，再对照断言检查自己的判断。

## 独立实验

1. [示例01_线程生命周期.java](src/main/java/learn/c05/s00/示例01_线程生命周期.java)　线程能启动第二次吗？
2. [示例02_响应中断.java](src/main/java/learn/c05/s00/示例02_响应中断.java)　中断等待中的线程后，中断标志会怎样？
3. [示例03_等待和结果可见性.java](src/main/java/learn/c05/s00/示例03_等待和结果可见性.java)　join 设了等待上限，返回时就一定能读取结果吗？

从根目录运行 `sh 脚本/运行.sh 05 00 01`，末尾两位是实验号。也可以在 IDE 中直接运行对应的 main。下面用第一个实验演示如何从 Maven 指定入口。

~~~sh
mvn -pl 05_并发与异步/00_线程与中断 compile exec:exec -Dlesson.main=learn.c05.s00.示例01_线程生命周期
~~~

## 运行步骤与预期结果

在项目根目录使用 JDK 17 和 Maven 执行

~~~sh
mvn -pl 05_并发与异步/00_线程与中断 test exec:exec
~~~

1. **谁执行任务？** 在命令行通常看到 main 和 cleaner。两个 Thread 对象都命名为 cleaner，直接调用 run 时记录的却是调用者。测试比较对象身份，即使有人把两个名字改成相同字符串也能判断。
2. **何时读结果？** 输入带空格，输出为 [Java]。工作线程修改数组，主线程确认工作线程终止后才读。线程终止前的动作对成功检测到它终止的线程可见，这就是这里不用 volatile 的原因。
3. **等待超时会停止任务吗？** 门闩初值为 1。join(20) 返回时，门闩仍然关着，读到的 isAlive() 是 true。Java 先算好 return 的值，再执行 finally 放行并等线程终止，最后才把先前的 true 交给调用者。返回的是取样时刻的状态。

## 继续实验　等待和结果可见性

[示例03_等待和结果可见性.java](src/main/java/learn/c05/s00/示例03_等待和结果可见性.java) · [等待和结果可见性测试.java](src/test/java/learn/c05/s00/等待和结果可见性测试.java)

从项目根目录运行 `sh 脚本/运行.sh 05 00 03`。

工作线程写“准备好”，然后打开 ready。主线程确认再读，得到“准备好”。短暂 join 后存活仍为 true，因为 resume 一直由主线程保管。放行并确认终止后，才能读到“已结束”。在第一次 join 前停断点，即使等几秒再继续，也没有别的线程替你打开 resume。

练习时把短等待改成 100 毫秒。耗时会变化，结果不会变化。若把两次放行都移到等待之后，两边可能各等对方，本例的就绪超时和 finally 是必要的退出路径。

[CountDownLatch 的可见性保证](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/concurrent/CountDownLatch.html)

## 易错点与反例

把 join 换成 sleep(20) 只会让调用方暂时休眠，既没有验证任务结束，也无法提供这里依赖的可见性保证。再看 interrupt，它是协作式请求。等待中的线程收到中断异常后恢复标志，并从任务退出。

## 递进练习

1. 对比空白输入和带内部空格的输入。提示：保留输出方括号。验收时三个空格得到 []，输入「 a b 」得到 [a b]。
2. 增加第二个清洗任务。提示：先启动两者，再分别 finish，用两个数组槽位保存。验收时无论结束顺序如何，输入「 b 」「 a 」始终按提交顺序显示 b、a。

[官方参考 · 创建与等待线程](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/lang/Thread.html)
