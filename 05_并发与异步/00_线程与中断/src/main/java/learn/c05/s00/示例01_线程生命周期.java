package learn.c05.s00;

import java.util.*;
import java.util.concurrent.*;

// 05.00 / 01　根目录执行 sh 脚本/运行.sh 05 00 01。
// 对照主例 线程等待.java，这次只看“线程生命周期”。
/** 线程能启动第二次吗？ */
public class 示例01_线程生命周期 {
    public static void main(String[] args) throws Exception {
        // getState 先读出 NEW。线程运行结束后是 TERMINATED。
        // 再调 start 会抛 IllegalThreadStateException，
        // 想再做一次相同任务需要新的线程或线程池。
        Thread t = new Thread(() -> System.out.println("正在执行任务"));
        System.out.println("启动前 " + t.getState());
        t.start();
        t.join(3000);
        if (t.isAlive()) throw new IllegalStateException("线程未结束");
        System.out.println("结束后 " + t.getState());
        // 已终止的 Thread 不能复用。可复用的是传入的任务。
        try {
            t.start();
        } catch (IllegalThreadStateException expected) {
            System.out.println("拒绝重复启动");
        }
    }
}
