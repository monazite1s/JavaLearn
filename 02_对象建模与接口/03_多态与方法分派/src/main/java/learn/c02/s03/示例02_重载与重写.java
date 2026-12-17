package learn.c02.s03;
import static learn.c02.s03.票种汇总.*;

// 02.03 / 02　根目录执行 sh 脚本/运行.sh 02 03 02。
// 本节的共用定义在 票种汇总.java。按住 Ctrl 或 ⌘ 点击用到的类型可以查看实现。
public class 示例02_重载与重写 {
    public static void main(String[] args) {
        // 分两列预测输出。classify 只看参数声明类型，price 要沿引用找实际对象。
        // 调试时展开两个变量，它们会指向同一张票。

        // classify 有两个不同参数列表。传入 free 时选择更具体的版本。
        // 传入 asTicket 时编译器只知道它是一张 Ticket，选择普通参数版本。
        // 若确实需要免票独有的 reason，先通过 instanceof 判断，匹配成功后用 gift 安全访问。
        FreeTicket free = new FreeTicket();
        Ticket asTicket = free;
        // 02 重载在编译期选定。比较参数的声明类型和调用结果。
        System.out.println("02 重载 " + classify(free) + " / " + classify(asTicket));
        if (asTicket instanceof FreeTicket gift) {
            System.out.println("02 免票来源 " + gift.reason());
        }
    }
}
