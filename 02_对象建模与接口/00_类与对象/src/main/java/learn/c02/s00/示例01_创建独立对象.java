package learn.c02.s00;
import static learn.c02.s00.取号窗口.*;

// 02.00 / 01　根目录执行 sh 脚本/运行.sh 02 00 01。
// 本节的共用定义在 取号窗口.java。按住 Ctrl 或 ⌘ 点击用到的类型可以查看实现。
public class 示例01_创建独立对象 {
    public static void main(String[] args) {
        // 在 east.next() 前打断点，记下两台机器各自的 count。
        // 单步进入 next，观察 ++count 如何先把 4 改为 5 再返回。第二次调用沿用 5。
        // 西窗仍从 0 开始，所以首号为 1。
        // 01 同一个类可以有多个实例。每次 new 都会执行构造方法。
        Counter east = new Counter("东窗", 4);
        Counter west = new Counter("西窗", 0);
        System.out.println("01 初始 " + east.describe() + " / " + west.describe());
        System.out.println("东窗取号 " + east.next());
        System.out.println("东窗再取 " + east.next());
        System.out.println("西窗首号 " + west.next());
    }
}
