# 异步组合

> 源码导读 · [本章导航](../README.md) · [整条路线](../../README.md)

先打开 [异步组合.java](src/main/java/learn/c05/s04/异步组合.java)，再对照 [异步组合测试.java](src/test/java/learn/c05/s04/异步组合测试.java)。在项目根目录执行 `sh 脚本/运行.sh 05 04`。

**异步解析失败时，如何避免把合法的负数误判成错误？**

## 前置知识与核心概念

先能使用 Future.get、Lambda 和整数解析。设想从两个表单字段读取调整量，其中负数完全合法。调用方既要知道合计，也要能告诉用户哪个字段的格式有问题。对所有失败统一返回 -1 会留下歧义。

CompletableFuture 既表示将来可用的值，也能注册依赖该值的计算。thenApply 接收正常值做转换，异常沿依赖关系传递。exceptionally 可将失败恢复成一个值，handle 能同时检查结果和异常，thenCombine 将两个正常结果组合成一个新结果。

## 先画值的依赖，再决定要在哪个线程等待

Future<T> 让你查询、等待或取消一次计算。CompletableFuture<T> 还能登记“上一步给我 T 后接着做什么”，也允许手动交付成功或失败。每接一段 thenApply 都会得到一个新的阶段。上游完成后，下游可以独立成功或失败，并不会改写上游已经交付的值。

从输入“ 42 ”沿着 number 往下走。supplyAsync 提交一个去空白的动作，交回 CompletableFuture<String>。thenApply 得到 String 后调用 parseInt，返回类型于是变成 CompletableFuture<Integer>。如果上游尚未完成，登记依赖就先返回，真正计算要等它完成。若上游已完成，普通回调甚至可能在登记它的线程里立即执行。

JS 的 Promise.then 能接住回调返回的另一个 Promise 并跟随它。Java 先问回调给的是普通 U，还是一个还要等的阶段。给 U 用 thenApply，给 CompletionStage<U> 且希望最终只拿 U 用 thenCompose。若两个请求可独立发出，先创建两份工作，再用 thenCombine 合并两个成功值。

输入 x 时 parseInt 抛异常，正常转换被跳过。exceptionally 可以恢复一个备用值，handle 同时看结果和错误，whenComplete 适合只观察并传递原来的成功或失败，观察逻辑自己也可能抛错。这里区分 -1 和无效输入，向用户返回不同状态。若输入引用为 null，清洗阶段已出错，不能再伪装成普通的数字格式问题。

### 按回调的返回类型选择连接方式

| 手上的值 | 接下来能做什么 | 连接方法 | 得到 |
| --- | --- | --- | --- |
| 未来的字符串 | String → Integer | thenApply | 未来的整数 |
| 未来的编号 | 编号 → 未来的昵称 | thenCompose | 未来的昵称 |
| 未来的昵称与未来的未读数 | 两个值 → 页面文案 | thenCombine | 未来的文案 |
| 可能失败的值 | 异常 → 同类型备用值 | exceptionally | 原成功值或备用值 |
| 可能失败的值 | 值、异常 → 新类型结果 | handle | 统一的新结果 |

### 从前端的 Promise 迁移过来

```js
const nickname = idPromise.then(lookup).then(name => name.trim())
const [name, count] = await Promise.all([nickname, unreadPromise])
```

假设 lookup 需要先拿到编号，返回一个 Promise。Java 可把两种映射写得更明确。第一行等查询返回的阶段，第二行直接转换字符串，第三行把两份独立数据拼成最终文案。

```java
var name = id.thenCompose(lookup);
var clean = name.thenApply(String::strip);
var view = clean.thenCombine(unread, (text, count) -> text + " · 未读 " + count);
```

成功路径相似，失败时别照搬直觉。`Promise.all` 会在某一项拒绝时提前拒绝。项目使用的 JDK 17 中，`thenCombine` 的一边已经失败时，另一边还可能继续等待，组合结果也仍在等待。打开[这个测试](src/test/java/learn/c05/s04/异步组合测试.java)的 `先失败的一支没有取消另一支`，在 `right.complete(3)` 前后分别查看 `combined.isDone()`。从 false 变为 true 只说明阶段结束，最终调用 get 仍会抛出异常。需要限制总等待时间时，再看下方实验 05。

[ECMAScript Promise.all](https://tc39.es/ecma262/multipage/control-abstraction-objects.html#sec-promise.all) · [Java 17 CompletionStage](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/concurrent/CompletionStage.html)

### 真的需要阻塞时再取值

get 可以响应等待线程的中断，带时限版本还可能抛 TimeoutException，任务失败通常包装为 ExecutionException。join 没有时限参数，异常完成通常抛非受检的 CompletionException。取消还可能抛 CancellationException。这里的 join 与 Thread.join 含义不同，一个取阶段结果，另一个等待线程终止。

普通回调可能由完成上游的线程执行。若上游已完成，也可能直接在登记回调的线程内执行。普通 CompletableFuture 的异步方法若未传执行器，通常用公共 ForkJoinPool，并行度不足时有备用行为。长时间阻塞的 IO 可能挤占公共池，实验 04 显式传入自己的线程池并在结束时关闭。

[Java 17 CompletableFuture](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/concurrent/CompletableFuture.html) · [CompletionStage](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/concurrent/CompletionStage.html)

## 代码结构

打开 [异步组合.java](src/main/java/learn/c05/s04/异步组合.java)，先沿 number 看字符串如何变为整数，再比较 parse 与 checked 的返回类型。total 只描述依赖关系，调用方负责决定在什么位置、最多等待多久。测试通过手动完成一个阶段来控制输入到达顺序。

[异步组合测试.java](src/test/java/learn/c05/s04/异步组合测试.java) 可单独运行。先预测每一步的值，再对照断言检查自己的判断。

## 独立实验

1. [示例01_阶段完成.java](src/main/java/learn/c05/s04/示例01_阶段完成.java)　同一阶段能被赋值两次吗？
2. [示例02_异常短路.java](src/main/java/learn/c05/s04/示例02_异常短路.java)　上游抛错后哪些步骤会跳过？
3. [示例03_异步依赖与合并.java](src/main/java/learn/c05/s04/示例03_异步依赖与合并.java)　未读数和编号已到，为什么有的阶段已完成，页面却仍在等？
4. [示例04_回调由谁执行.java](src/main/java/learn/c05/s04/示例04_回调由谁执行.java)　普通回调和指定线程池的回调分别在哪个线程上执行？
5. [示例05_超时与任务生命期.java](src/main/java/learn/c05/s04/示例05_超时与任务生命期.java)　两个调用者共享任务时，能否只让其中一个超时？

从根目录运行 `sh 脚本/运行.sh 05 04 01`，末尾两位是实验号。也可以在 IDE 中直接运行对应的 main。下面用第一个实验演示如何从 Maven 指定入口。

~~~sh
mvn -pl 05_并发与异步/04_异步编排 compile exec:exec -Dlesson.main=learn.c05.s04.示例01_阶段完成
~~~

## 运行步骤与预期结果

在项目根目录使用 JDK 17 和 Maven 执行

~~~sh
mvn -pl 05_并发与异步/04_异步编排 test exec:exec
~~~

1. **正常转换。** 后台任务先去掉空白，得到字符串「42」，后继阶段才能执行 parseInt。最后的 get 在两秒内等待整数 42。前两步之间无需调用 get。
2. **追踪错误。** 输入 -1 能成功解析，输入 x 抛出 NumberFormatException。parse 对两者都输出 -1。checked 将前者保留为 OptionalInt[-1]，后者显示 OptionalInt.empty。如果输入引用本身为 null，清洗阶段失败，测试要求继续传播。
3. **两个输入汇合。** 先创建两个阶段，再登记相加操作，20 和 22 无论谁先完成都得到 42。测试中第二个阶段暂时没有值，合计必须保持未完成。调用 complete 后才能得到 15。

## 继续实验　异步依赖与合并

[示例03_异步依赖与合并.java](src/main/java/learn/c05/s04/示例03_异步依赖与合并.java) · [异步依赖与合并测试.java](src/test/java/learn/c05/s04/异步依赖与合并测试.java)

从项目根目录运行 `sh 脚本/运行.sh 05 04 03`。

在调试器里把断点放在三次 complete 之后。未来值可以手动完成，一个异步依赖图无须启动三个线程才能验证。

| 已交付 | 已经能够执行 | 仍在等 | view.isDone() |
| --- | --- | --- | --- |
| 未读 3 | 未读这一支已完成 | 还没有编号 | false |
| 编号 7 | 调用 lookup，拿到昵称阶段 | 昵称值 | false |
| 昵称“  小林  ” | strip 和拼接 | 无 | true |

最容易误判的是第二行。控制台会显示 `nested=true nickname=false view=false`。`thenApply(key -> nickname)` 此时外层已经完成，拿到的是另一个未完成的阶段。`thenCompose` 让后继直接等里面的 String。最后应看到 `小林 · 未读 3`。改成昵称先到，页面就要等未读。测试还验证了编号失败时查昵称不会执行。

**只改一个方法名。** 在示例 03 的副本中把 `id.thenCompose(lookup)` 改成 `id.thenApply(lookup)`，保持左侧声明原样。先判断会出现编译错误、运行时异常，还是一直等不到结果。

<details>
<summary>展开看 javac 的类型推导，以及为什么加一次 get 不是合适的修复</summary>

把泛型字母换成这里的实际类型来读。对 `thenApply`，回调返回什么类型 U，整个表达式就得到 `CompletableFuture<U>`。

1. 从左边 `CompletableFuture<String> name` 看，U 应该是 `String`。
2. 从右边看，`lookup` 收到编号，返回 `CompletableFuture<String>`。若直接包装它，结果就是 `CompletableFuture<CompletableFuture<String>>`。
3. JDK 17 的 javac 在这一行就会报告类型约束冲突。编辑器提示中的 `String` 和 `CompletableFuture<String>` 正好对应前两步。

若临时把左边改成 `var`，错误会移到下一行的 `String::strip`，它接收到的还是一个阶段。调用阻塞式 `get()` 等出结果会占住执行回调的线程。这里要让后续步骤等昵称就绪时再执行，把方法名恢复为 `thenCompose` 即可。源码下半段的 `nested` 保留了两层的合法写法，可以直接观察外层先完成。

</details>

## 继续实验　回调由谁执行

[示例04_回调由谁执行.java](src/main/java/learn/c05/s04/示例04_回调由谁执行.java) · [回调由谁执行测试.java](src/test/java/learn/c05/s04/回调由谁执行测试.java)

从项目根目录运行 `sh 脚本/运行.sh 05 04 04`。

先对照 caller 和 observed。本机 JDK 17 从 main 运行时通常两者都为 main。可以依赖的是 delegated 使用我们创建的 profile-worker。不要把一次观察写成“所有普通回调都跑在主线程”的测试。

## 继续实验　超时与任务生命期

[示例05_超时与任务生命期.java](src/main/java/learn/c05/s04/示例05_超时与任务生命期.java) · [超时与任务生命期测试.java](src/test/java/learn/c05/s04/超时与任务生命期测试.java)

从项目根目录运行 `sh 脚本/运行.sh 05 04 05`。

依次看到 true、true、false、42。第一次是 get 自己超时，第二次是副本因超时而异常完成，所以 get 抛的外层异常类型也不同。此时原阶段仍未完成。放行后原阶段交付 42。若直接在 original 上调用 orTimeout，另一个读者也会面对同一个超时结果。

再思考一个故障。前端停止等待时，后端写库可能已经完成。界面显示超时无法证明“没有写入”。重试前需要能查到请求状态，或用稳定的业务键去重。

## 易错点与反例

thenApply 的回调可能由完成上游的线程执行，也可能在注册时由调用者执行。不能凭方法名断定另开线程。对 get 设限仅限制等待时间，耗时的后台工作仍需独立的超时和取消策略。

## 递进练习

1. 补测整数溢出输入。提示：给 checked 传入 2147483648 和最大合法整数。验收时一个为空，一个能原样取回。
2. 把 total 的求和改成 Math.addExact。提示：在组合阶段检测溢出。验收时最大整数加 1，get 抛出 ExecutionException，沿原因链找到 ArithmeticException。

[官方参考 · 异步组合](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/concurrent/CompletableFuture.html)
