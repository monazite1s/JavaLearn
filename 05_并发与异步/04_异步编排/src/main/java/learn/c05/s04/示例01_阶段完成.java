package learn.c05.s04;

import java.util.*;
import java.util.concurrent.*;

// 05.04 / 01　根目录执行 sh 脚本/运行.sh 05 04 01。
// 对照主例 异步组合.java，这次只看“阶段完成”。
/** 同一阶段能被赋值两次吗？ */
public class 示例01_阶段完成 {
    public static void main(String[] args) throws Exception {
        // complete 的返回值表示本次尝试有没有使阶段完成。
        // 3 先成功，第二次传 7 返回 false，不会覆盖原值。下游拿到 3 后加倍得到 6。
        var source = new CompletableFuture<Integer>();
        // 登记依赖只会得到另一个未来值，这里没有调用线程池。先画两个空圆圈。
        // complete(3) 把第一个圈填成 3，第二个圈才能用它算出 6。
        // 再交一次 7 不会把已完成的圈重新打开。
        var doubled = source.thenApply(n -> n * 2);
        System.out.println("输入前已完成 " + doubled.isDone());
        System.out.println("接受 3 " + source.complete(3));
        System.out.println("接受 7 " + source.complete(7));
        System.out.println("最终值 " + doubled.get(2, TimeUnit.SECONDS));
    }
}
