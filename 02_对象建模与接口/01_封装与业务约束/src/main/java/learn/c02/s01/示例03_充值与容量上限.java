package learn.c02.s01;
import static learn.c02.s01.钱包扣款.*;

// 02.01 / 03　根目录执行 sh 脚本/运行.sh 02 01 03。
// 本节的共用定义在 钱包扣款.java。按住 Ctrl 或 ⌘ 点击用到的类型可以查看实现。
public class 示例03_充值与容量上限 {
    public static void main(String[] args) {
        // 余额 8，容量 10。先算还能接纳多少，再看充值值。
        // 失败后要继续检查余额，才能排除“返回 false 但已写入”的错误。

        // 小钱包只剩 2 元空间。请求 3 失败，2 成功，再存 1 失败。进入 deposit 查看比较顺序。
        // 若先算 balance + amount，传入很大的正整数时可能绕回负数，导致上限判断失效。
        // 03 充值和支出共享同一个状态约束。
        Wallet small = new Wallet(8, 10);
        for (int amount : new int[]{3, 2, 1}) {
            System.out.println("03 充值 " + amount + " 成功=" + small.deposit(amount)
                    + " 余额=" + small.balance());
        }
    }
}
