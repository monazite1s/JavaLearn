package learn.c06.s02;

import java.lang.ref.*;

// 06.02　读不到弱引用中的对象，是否足以证明它刚刚被垃圾收集？
// 在项目根目录运行 sh 脚本/运行.sh 06 02。对应断言在 弱引用回收测试.java。

// 拿不到弱引用，能证明刚发生了垃圾回收吗？
// 可以把可达性看作一次从根出发的图遍历。活动线程仍使用的引用、
// 已加载类里的某些静态引用等都可能让对象保持可达。两个对象相互引用却与根失去连接，仍可能被回收。
// 长寿命集合一直保留无用对象，则可能造成逻辑上的内存泄漏。
//
// WeakReference 让你在对象尚可取得时临时访问它，而不会单凭这条弱连接就让对象一直存活。
// get 的结果可能为 null。取一次放进局部变量再使用，可避免两次读取之间状态变化。
// 作为缓存时要准备未命中路径。

// 普通变量可以形成强引用，从可达的强引用路径仍能访问对象时，垃圾收集器不能把它当作仅弱可达对象处理。
// WeakReference 包装的是一条弱引用。
// ReferenceQueue 可以接收注册过的引用包装器，允许程序在合适的时机清理关联记录。
/** 弱引用已经取不到对象，能断定垃圾回收刚刚发生了吗？ */
public class 弱引用回收 {
    // 读取命中。用新建字符串作为目标，强引用仍在。get 返回 hit，身份比较为 true。
    // 此时局部变量也能在使用期间保持目标可达。
    // 1. get 一次，后续使用局部强引用，避免两次读取之间发生变化。
    static String read(WeakReference<String> ref) {
        String value = ref.get();
        return value == null ? "miss" : value;
    }

    // 这里主动 clear 清除的是引用与目标之间的关联。另一个强引用还可继续使用同一目标。
    // 主动 enqueue 演示队列收到的是引用对象本身。
    // 两种动作都不足以证实收集器运行过，更无法说明哪一刻释放了多少字节，因此测试不依赖 System.gc
    // 的时机。
    // 清除引用。调用 clear 后再读得到 miss，owner 却还能打印 hit。
    // 紧接着非阻塞 poll 得到 null，说明手工清除没有自动提交队列通知。
    // 2. 主动切断这一条引用，不影响持有同一对象的其他变量。
    static boolean clearAndCheck(WeakReference<String> ref, String owner) {
        ref.clear();
        return ref.get() == null && owner.length() > 0;
    }

    // 处理通知。 显式调用 enqueue，第一次 poll 取回的正是 ref 包装器，
    // 第二次 poll 返回 null。所以输出 true。此时无法通过取出的包装器重新得到目标对象。
    // 3. 主动入队，使用非阻塞 poll 验证取出的引用对象。
    static boolean notifyOnce(WeakReference<String> ref, ReferenceQueue<String> queue) {
        return ref.enqueue() && queue.poll() == ref && queue.poll() == null;
    }

    public static void main(String[] args) throws Exception {
        String owner = new String("hit");
        var queue = new ReferenceQueue<String>();
        var ref = new WeakReference<>(owner, queue);
        System.out.println("实验1 读取=" + read(ref) + " 同一对象=" + (owner == ref.get()));
        boolean cleared = clearAndCheck(ref, owner);
        System.out.println("实验2 已清除=" + cleared + " 再读=" + read(ref)
            + " 强引用=" + owner + " 队列为空=" + (queue.poll() == null));
        System.out.println("实验3 主动入队并取出一次=" + notifyOnce(ref, queue));
        Reference.reachabilityFence(owner); // 让强引用持续到明确的观察点
    }

    // 本例三步都由代码驱动，能证明引用接口的行为，不能证明垃圾收集器已经运行，也没有测量释放了多少字节。
    // 显式请求 System.gc() 后马上断言引用为空，会依赖收集器策略和其他强引用，测试容易忽过忽败。
    // 自测　为同一个 owner 创建两个弱引用。可先仅清除第一个并保留强引用。
    // 验收时前者返回 miss，后者仍返回 hit。
}
