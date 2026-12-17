package learn.c02.s01;
import static learn.c02.s01.钱包扣款.*;

// 02.01 / 02　根目录执行 sh 脚本/运行.sh 02 01 02。
// 本节的共用定义在 钱包扣款.java。按住 Ctrl 或 ⌘ 点击用到的类型可以查看实现。
public class 示例02_扣款前检查余额 {
    public static void main(String[] args) {
        // 余额从 10 变为 6 后，请求 7 会被第一行判断挡住。负数和零也提前返回。
        // 观察最后一次恰好支付 6，判断条件使用大于，允许刚好花完。把每行输出里的操作前后值并排比较。
        // 02 先读请求，再预测返回值和剩余余额。
        Wallet wallet = new Wallet();
        for (int amount : new int[]{4, 7, -2, 0, 6}) {
            int before = wallet.balance();
            boolean accepted = wallet.spend(amount);
            System.out.println("02 支出 " + amount + " 成功=" + accepted
                    + " 余额 " + before + " -> " + wallet.balance());
        }
    }
}
