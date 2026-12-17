package learn.c02.s03;
import static learn.c02.s03.票种汇总.*;

// 02.03 / 01　根目录执行 sh 脚本/运行.sh 02 03 01。
// 本节的共用定义在 票种汇总.java。按住 Ctrl 或 ⌘ 点击用到的类型可以查看实现。
public class 示例01_向上转型 {
    public static void main(String[] args) {
        // 在第一组输出前查看 free 和 asTicket。两个引用都指向 FreeTicket。
        // 编译器能在 Ticket 上找到 price，因此允许调用。
        // 运行时进入 FreeTicket.price，两次都返回 0。getClass 显示真实类型，便于观察。
        // 01 两个变量引用同一张票，声明的类型不同。
        FreeTicket free = new FreeTicket();
        Ticket asTicket = free;
        System.out.println("01 实际类型 " + asTicket.getClass().getSimpleName());
        System.out.println("01 两次计价 " + free.price() + " / " + asTicket.price());
    }
}
