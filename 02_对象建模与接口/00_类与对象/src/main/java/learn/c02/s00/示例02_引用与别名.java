package learn.c02.s00;
import static learn.c02.s00.取号窗口.*;

// 02.00 / 02　根目录执行 sh 脚本/运行.sh 02 00 02。
// 本节的共用定义在 取号窗口.java。按住 Ctrl 或 ⌘ 点击用到的类型可以查看实现。
public class 示例02_引用与别名 {
    public static void main(String[] args) {
        // 先在纸上只画一个 Counter，再从 east 和 partner 各画一条箭头指向它。
        // 把任意一条箭头用来调用 next，另一条箭头读到的也会随之变化。

        // partner = east 没有出现 new。画两个变量框，让箭头都指向东窗。
        // 通过 partner 取号，east 也能看到 7。这里用 == 比较两个引用是否指向同一对象。
        Counter east = new Counter("东窗", 6);
        // 02 只复制引用，两个名字指向同一个对象。
        Counter partner = east;
        System.out.println("02 同一对象 " + (partner == east));
        partner.next();
        System.out.println("另一位同事取号后 " + east.describe());
    }
}
