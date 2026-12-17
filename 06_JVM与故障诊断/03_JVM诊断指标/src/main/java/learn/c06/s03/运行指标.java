package learn.c06.s03;

import java.lang.management.*;
import java.lang.ref.Reference;

// 06.03　看到当前 JVM 的堆用量，怎样判断已承诺的空间还剩多少？
// 在项目根目录运行 sh 脚本/运行.sh 06 03。对应断言在 运行指标测试.java。

// 一次内存截图能解释一次慢请求吗？
// MemoryMXBean 提供当前虚拟机的内存视图。used 是当前使用量，可能包含尚未回收的垃圾。
// committed 是已保证可供虚拟机使用的量，max 是可能达到的上限，返回 -1 代表未定义。
// 它们与操作系统看到的整个进程占用不是同一个数。
//
// 判断慢请求还需要看同一时间窗里的请求量、延迟、各收集器的累计次数与耗时差，以及线程栈。
// 计数器无定义时可能给 -1，不能拿它做差。若耗时飙升时大量线程卡在同一监视器，应该先找持有者，
// 盲目加堆无助于释放那把锁。

// MemoryUsage 给出已使用量 used、已承诺容量 committed 与定义的上限 max。
// 已使用量可能包含已经不可达但尚未回收的对象。已承诺容量是 JVM 保证可以使用的容量，上限可以未定义。
// 比较同一份快照时，已使用量不会超过已承诺量。
/** 堆使用量突然升高，就足以说明程序存在内存泄漏吗？ */
public class 运行指标 {
    // 定位进程。exec:exec 会启动独立的 Java 进程。
    // 打印的 PID 属于示例 JVM，Maven 在另一个进程运行。每次启动 PID 与堆初值都可能变化。
    // 1. 保留未定义的上限，避免把 -1 当作真实容量。
    static String usage(MemoryUsage heap) {
        return heap.getUsed() + "/" +
            (heap.getMax() == -1 ? "unknown" : heap.getMax()) + " bytes";
    }

    // 假设 used=60、committed=80、max=120，单位都是 MiB。
    // 当前已承诺的空间里还有 20，离上限有 60，中间 40 还没有承诺。
    // 下次采样 used 变成 45，差值 -15 只说明两次采样之间净减少了 15，
    // 期间仍可能分配了大量短命对象。
    // 核对同一时刻。若已使用 7 字节、已承诺 10 字节、上限 20 字节，承诺容量内还有 3 字节。
    // 测试用这组人为构造的数值验证公式。运行时读到的是更大的真实数值。
    // 2. 同一次采样内相减，避免混用不同时间点的数据。
    static long available(MemoryUsage heap) {
        return heap.getCommitted() - heap.getUsed();
    }

    // 跨时刻比较。创建一个负载大小为 1 MiB 的数组，再读一次堆快照。
    // 最后使用可达性屏障，让数组在采样期间仍然存活。两次已用量之差可能为正、零甚至为负。
    // 3. 差值允许为负数，期间可能发生回收。
    static long delta(MemoryUsage before, MemoryUsage after) {
        return after.getUsed() - before.getUsed();
    }

    // 接着运行同包的示例03 让一个读线程在锁外等候，查看当时究竟是谁持有锁。
    // 项目根目录执行 sh 脚本/运行.sh 06 03 03。
    public static void main(String[] args) throws Exception {
        var bean = ManagementFactory.getMemoryMXBean();
        var before = bean.getHeapMemoryUsage();
        System.out.println("实验1 独立 JVM pid=" + ProcessHandle.current().pid()
            + " 已用/上限=" + usage(before));
        System.out.println("实验2 已承诺=" + before.getCommitted()
            + " 承诺内空余=" + available(before));
        byte[] data = new byte[1024 * 1024];
        data[0] = 1;
        var after = bean.getHeapMemoryUsage();
        System.out.println("实验3 再次采样=" + usage(after)
            + " 已用变化=" + delta(before, after));
        Reference.reachabilityFence(data);
    }

    // 采样更新粒度、打印造成的额外分配、期间发生的回收都会影响差值。
    // 不能把差值当作对象精确大小，也不能凭一次增长断定泄漏。
    // 应在相似负载下连续观察回收后的基线，需要时再检查保留对象的引用链。
    // 自测　增加一行以 MiB 显示 committed。可先使用浮点数除以 1024 两次。
    // 验收时 1572864 字节显示 1.5 MiB。
}
