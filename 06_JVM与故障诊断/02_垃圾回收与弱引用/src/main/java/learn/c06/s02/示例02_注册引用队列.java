package learn.c06.s02;

import java.util.*;
import java.lang.ref.*;
import java.lang.management.*;

// 06.02 / 02　根目录执行 sh 脚本/运行.sh 06 02 02。
// 对照主例 弱引用回收.java，这次只看“注册引用队列”。
/** 未注册队列的引用能主动入队吗？ */
public class 示例02_注册引用队列 {
    public static void main(String[] args) throws Exception {
        // 队列接收的是引用对象。创建弱引用时是否关联了队列决定 enqueue 能否把它放进去。
        // 取出的对象要和当初创建的引用比身份，不能拿它和 owner 直接比较。
        // 手动入队不意味着刚好发生了一次 GC。

        // plain 因未绑定引用队列，enqueue() 直接返回 false。bound 绑定了 queue，
        // 取到已注册引用 true 是因为 poll() 从队列取出并返回了该弱引用实例。
        var queue = new ReferenceQueue<Object>();
        var owner = new Object();
        var plain = new WeakReference<>(owner);
        var bound = new WeakReference<>(owner, queue);
        System.out.println("未注册 " + plain.enqueue());
        System.out.println("已注册 " + bound.enqueue());
        System.out.println("取到已注册引用 " + (queue.poll() == bound));
        Reference.reachabilityFence(owner);
    }
}
