package learn.c05.s01;

import java.util.concurrent.*;
import java.util.List;

// 05.01　为什么分开检查和扣减会超卖，锁住同一个对象却可以阻止它？
// 在项目根目录运行 sh 脚本/运行.sh 05 01。对应断言在 库存扣减测试.java。

// 库存最后是零，为什么还能多卖一件？
// 先定业务规则。库存从 1 开始，每次成功对应一次扣减，成功次数加剩余库存必须等于 1。
// 仅检查剩余库存非负会漏掉两个请求都拿到了成功响应的情况。
//
// 可见性关心写入何时保证被另一线程看见。原子性关心一组操作会不会被其他参与者插进来。
// 有序性关心哪些步骤能保证先后。volatile 能发布一个字段的变化，却无法让检查和扣减自动成为一步。
// 同步实例方法以 this 为监视器，离开同步方法时释放锁，之后拿到同一把锁的人能看到之前的写入。

// 下面先看 buy 保住了什么，再把 splitBuy 里的时间线和它对照。
// 临界区指必须控制并发进入的代码段。这里从检查 stock 到写回，使用同一把锁覆盖全过程。
public class 库存扣减 {
    private int stock = 1;

    // 把库存检查也放进临界区，第二人拿到锁后重新读取，才知道第一人已买走。锁不同对象就没有互斥。
    // 两个 JVM 也不能共享这个监视器，跨实例更新要在真正持有状态的地方保护，参看 11.05
    // 的数据库条件更新。
    // 顺序基线。输出 [true, false]。第一次检查读到 1，扣减后变成 0。
    // 第二次从开头重新检查，因此直接返回 false。
    // 1. 把判断与写入放在同一个对象的监视器内。
    synchronized boolean buy() {
        if (stock == 0) return false;
        stock--;
        return true;
    }

    // 2. 故意把读取和写回拆开。返回 [true, true] 加上库存 0，成功次数加余额变成了 2。
    private boolean splitBuy(CyclicBarrier bothRead) throws Exception {
        // 把 stock-- 展开成读、减、写。A 读到 1，B 也读到 1，两个局部变量彼此独立。
        // A 把 0 写回，B 再把 0 写回，二者都返回 true。
        // CyclicBarrier(2) 要等两人都走到检查点才一起放行，故意制造这条交错路径。
        // 真实事故不一定每次都能复现。
        int before = stock;
        bothRead.await(3, TimeUnit.SECONDS);
        if (before == 0) return false;
        // 就算 stock 是 volatile，局部副本 before 也不会自动重读。
        stock = before - 1;
        return true;
    }

    // 保护整段操作。将会合点移到 buy 外面，两人从同一起点竞争锁。先进去的人完成扣减，后来者读到 0。
    // 结果一真一假。列表按提交次序排列，无法预言哪个位置为真。
    // 3. 固定请求数量和起始库存，只切换临界区。
    List<Boolean> race(boolean protect) throws Exception {
        var gate = new CyclicBarrier(2);
        Callable<Boolean> request = () -> {
            if (!protect) return splitBuy(gate);
            gate.await(3, TimeUnit.SECONDS); // 等同伴时不能占着库存锁
            return buy();
        };
        var pool = Executors.newFixedThreadPool(2);
        try {
            var first = pool.submit(request);
            var second = pool.submit(request);
            return List.of(first.get(5, TimeUnit.SECONDS), second.get(5, TimeUnit.SECONDS));
        } finally {
            pool.shutdownNow();
        }
    }

    // 接着运行同包的示例03 把 volatile 配合读写两步与 AtomicInteger.incrementAndGet 对照。
    // 项目根目录执行 sh 脚本/运行.sh 05 01 03。
    public static void main(String[] args) throws Exception {
        var single = new 库存扣减();
        System.out.println("实验1 依次购买=" + List.of(single.buy(), single.buy()));
        var unsafe = new 库存扣减();
        System.out.println("实验2 分开检查=" + unsafe.race(false) + " 剩余=" + unsafe.stock);
        var safe = new 库存扣减();
        System.out.println("实验3 同步购买=" + safe.race(true) + " 剩余=" + safe.stock);
    }

    // 把 stock 标记为 volatile 也阻止不了两人先后读到 1 再写回。
    // 另一个常见错误是在 synchronized 方法内部等待两人到齐。
    // 第一个请求占着锁等待，第二个根本进不来，这里的带时限等待最终会报错。
    // 自测　加入构造器传入初始库存，保留无参默认值。可先分别创建库存为 0 和 2 的对象。
    // 验收时同步购买的成功数分别为 0 和 2。
}
