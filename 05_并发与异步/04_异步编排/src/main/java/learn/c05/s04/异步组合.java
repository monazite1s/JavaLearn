package learn.c05.s04;

import java.util.concurrent.*;
import java.util.OptionalInt;

// 05.04　多个阶段怎样组合结果，非法文本和合法的 -1 还能区分吗？
// 在项目根目录运行 sh 脚本/运行.sh 05 04。对应断言在 异步组合测试.java。

// 先画值的依赖，再决定要在哪个线程等待
// Future<T> 让你查询、等待或取消一次计算。
// CompletableFuture<T> 还能登记“上一步给我 T 后接着做什么”，
// 也允许手动交付成功或失败。每接一段 thenApply 都会得到一个新的阶段。
// 上游完成后，下游可以独立成功或失败，并不会改写上游已经交付的值。
//
// JS 的 Promise.then 能接住回调返回的另一个 Promise 并跟随它。
// Java 先问回调给的是普通 U，还是一个还要等的阶段。
// 给 U 用 thenApply，给 CompletionStage<U> 且希望最终只拿 U 用
// thenCompose。若两个请求可独立发出，先创建两份工作，再用 thenCombine
// 合并两个成功值。
//
// 用前端代码读一遍示例03里的签名。
// const nickname = idPromise.then(lookup).then(name => name.trim())
// const [name, count] = await Promise.all([nickname, unreadPromise])
// Java 里的 lookup 返回另一个阶段，先 thenCompose(lookup)，再 thenApply(String::strip)。
// 合并两项时直接用 thenCombine(unread, ...)。这个对照只描述成功路径，异常传播规则另看下文。

/** 异步解析失败时，如何避免把合法的负数误判成错误？ */
public class 异步组合 {
    // 正常转换。后台任务先去掉空白，得到字符串「42」，后继阶段才能执行 parseInt。
    // 最后的 get 在两秒内等待整数 42。前两步之间无需调用 get。
    // 1. 组合清洗与解析。中间阶段不阻塞等待上游。
    static CompletableFuture<Integer> number(String input) {
        // 从输入“ 42 ”沿着 number 往下走。
        // supplyAsync 提交去空白的动作，交回 CompletableFuture<String>。
        // thenApply 得到 String 后调用 parseInt，返回类型变成 CompletableFuture<Integer>。
        // 如果上游尚未完成，登记依赖就先返回，真正计算要等它完成。
        // 若上游已完成，普通回调甚至可能在登记它的线程里立即执行。
        // () -> input.strip() 不收参数，捕获调用时传进来的 input。
        // Integer::parseInt 在这个位置等价于 text -> Integer.parseInt(text)。
        // text 是上一步的结果。在 return 这一行停下，观察 cleaned.isDone()。
        // 无论此刻返回 true 还是 false，都可以登记下一步，调用方不需要轮询。
        CompletableFuture<String> cleaned = CompletableFuture.supplyAsync(() -> input.strip());
        return cleaned.thenApply(Integer::parseInt);
    }

    // 追踪错误。输入 -1 能成功解析，输入 x 抛出 NumberFormatException。
    // parse 对两者都输出 -1。checked 将前者保留为 OptionalInt[-1]，
    // 后者显示 OptionalInt.empty。
    // 如果输入引用本身为 null，清洗阶段失败，测试要求继续传播。
    // 2. 传统做法会丢失错误信息，也会与正常的 -1 冲突。
    static int parse(String input) throws Exception {
        return number(input).exceptionally(error -> -1).get(2, TimeUnit.SECONDS);
    }

    static OptionalInt checked(String input) throws Exception {
        // 输入 x 时 parseInt 抛异常，正常转换被跳过。
        // exceptionally 可以恢复一个备用值，handle 同时看结果和错误，
        // whenComplete 适合只观察并传递原来的成功或失败，观察逻辑自己也可能抛错。
        // 这里区分 -1 和无效输入，向用户返回不同状态。
        // 若输入引用为 null，清洗阶段已出错，不能再伪装成普通的数字格式问题。
        return number(input).handle((value, error) -> {
            // 这里的正常值也可能是 -1，因此用 OptionalInt.of 包住它。
            // 格式溢出与非数字文本都由 parseInt 抛 NumberFormatException。
            if (error == null) return OptionalInt.of(value);
            if (error.getCause() instanceof NumberFormatException) return OptionalInt.empty();
            throw new CompletionException(error); // 不能把程序错误伪装成格式错误
        }).get(2, TimeUnit.SECONDS);
    }

    // 两个输入汇合。先创建两个阶段，再登记相加操作，20 和 22 无论谁先完成都得到 42。
    // 测试另用 12 和待定的右值。先得到 12 时合计还没完成，直到右边 complete(3) 才得到 15。
    // 3. 观察本项目 JDK 17 上的 thenCombine。如果一边已经失败，另一边迟迟没有结束，
    // 仍可能拿不到组合结果。JS 的 Promise.all 遇到拒绝便能提早拒绝。
    // 打开异步组合测试里的“先失败的一支没有取消另一支”，在 right.complete 前后看 isDone。
    static CompletableFuture<Integer> total(CompletableFuture<Integer> left,
                                            CompletableFuture<Integer> right) {
        return left.thenCombine(right, Integer::sum);
    }

    // 接着运行同包的示例03 先跑昵称与未读数，04 看回调由谁执行，05 区分等待超时与任务结束。
    // 项目根目录执行 sh 脚本/运行.sh 05 04 03。
    public static void main(String[] args) throws Exception {
        System.out.println("实验1 去空格后=" + number(" 42 ").get(2, TimeUnit.SECONDS));
        System.out.println("实验2 默认值=" + parse("-1") + " / " + parse("x"));
        System.out.println("  保留状态=" + checked("-1") + " / " + checked("x"));
        var combined = total(number(" 20 "), number("22"));
        System.out.println("实验3 两项合计=" + combined.get(2, TimeUnit.SECONDS));
    }

    // thenApply 的回调可能由完成上游的线程执行，也可能在注册时由调用者执行。不能凭方法名断定另开线程。
    // 对 get 设限仅限制等待时间，耗时的后台工作仍需独立的超时和取消策略。
    // 自测　补测整数溢出输入。可先给 checked 传入 2147483648 和最大合法整数。
    // 验收时一个为空，一个能原样取回。
}
