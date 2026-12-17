package learn.c02.s01;
import static learn.c02.s01.钱包扣款.*;

// 02.01 / 01　根目录执行 sh 脚本/运行.sh 02 01 01。
// 本节的共用定义在 钱包扣款.java。按住 Ctrl 或 ⌘ 点击用到的类型可以查看实现。
public class 示例01_公开字段的风险 {
    public static void main(String[] args) {
        // OpenWallet 允许直接写字段。
        // 余额 10 减去 11 得到 -1，算术本身成功了，业务约束却被破坏。
        // 即使把字段藏起来，再提供任意写入的 setBalance，也会留下同样的问题。
        // 01 任何人都能直接写余额时，一行减法就能破坏约定。
        OpenWallet open = new OpenWallet();
        open.balance -= 11;
        System.out.println("01 直接改字段 " + open.balance);
    }
}
