package learn.c02.s03;
import static learn.c02.s03.票种汇总.*;

// 02.03 / 03　根目录执行 sh 脚本/运行.sh 02 03 03。
// 本节的共用定义在 票种汇总.java。按住 Ctrl 或 ⌘ 点击用到的类型可以查看实现。
public class 示例03_混合票种汇总 {
    public static void main(String[] args) {
        // 观察循环中同一行 ticket.price() 分别算出 20、0、10、20。
        // total 只负责加法，票种负责价格。空篮没有元素，sum 就保留初始值 0。
        FreeTicket free = new FreeTicket();
        // 03 新增半价票，汇总算法完全不用知道有哪些子类。
        Ticket[] basket = {new Ticket(), free, new HalfTicket(), new Ticket()};
        int subtotal = 0;
        for (Ticket ticket : basket) {
            subtotal += ticket.price();
            System.out.println("03 " + ticket.getClass().getSimpleName()
                    + " 本张=" + ticket.price() + " 小计=" + subtotal);
        }
        System.out.println("总额=" + total(basket) + " 空篮=" + total(new Ticket[]{}));
    }
}
