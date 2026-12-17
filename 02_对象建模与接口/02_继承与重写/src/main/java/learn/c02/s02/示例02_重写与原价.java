package learn.c02.s02;
import static learn.c02.s02.票价继承.*;

// 02.02 / 02　根目录执行 sh 脚本/运行.sh 02 02 02。
// 本节的共用定义在 票价继承.java。按住 Ctrl 或 ⌘ 点击用到的类型可以查看实现。
public class 示例02_重写与原价 {
    public static void main(String[] args) {
        // 原价是 1 时，整数除法会令学生价变成 0。若真实规则要求最低价 1，要额外约定免费票如何处理。
        // 示例只验证当前规则。

        // 价格单位为整数元。规则规定先把实付金额除以二取整，再用原价减去实付求节省金额。
        // 21 元时实付 10，节省 11。若改成先算优惠额，结果会相差一元。观察 1 元时的极端情况。
        // 02 比较父类原价和重写后的实付价。
        for (int listed : new int[]{0, 1, 20, 21}) {
            StudentTicket ticket = new StudentTicket("日场", listed);
            System.out.println("02 原价=" + ticket.listPrice()
                    + " 实付=" + ticket.price() + " 节省=" + ticket.saving());
        }
    }
}
