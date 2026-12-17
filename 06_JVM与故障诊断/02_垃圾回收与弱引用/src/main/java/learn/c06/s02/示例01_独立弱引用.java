package learn.c06.s02;

import java.util.*;
import java.lang.ref.*;
import java.lang.management.*;

// 06.02 / 01　根目录执行 sh 脚本/运行.sh 06 02 01。
// 对照主例 弱引用回收.java，这次只看“独立弱引用”。
/** 同一对象的两条弱引用可以分别失效吗？ */
public class 示例01_独立弱引用 {
    public static void main(String[] args) throws Exception {
        // 两条弱引用是两个独立的对象。清掉 first 指向目标的边不会顺手清掉 second。
        // 这里检验程序主动做了什么，不以收集器何时调度为前提。

        // 两份弱引用指向同一对象。只对第一份调用 clear 会切断这一条引用，
        // refersTo(null) 为 true，第二条仍然能指向原对象。
        Object owner = new Object();
        var first = new WeakReference<>(owner);
        var second = new WeakReference<>(owner);
        first.clear();
        System.out.println("第一条已清除 " + first.refersTo(null));
        System.out.println("第二条仍命中 " + second.refersTo(owner));
        Reference.reachabilityFence(owner);
    }
}
