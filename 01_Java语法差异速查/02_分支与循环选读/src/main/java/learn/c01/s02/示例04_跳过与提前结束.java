package learn.c01.s02;

/** continue 和 break 各自跳过哪些输出？ */
public class 示例04_跳过与提前结束 {
    public static void main(String[] args) {
        // 同一批输入有两层决策。第 3 项被取消，只跳过自己，4、5 仍要处理。
        // 第 6 项是整批的停止信号，7、8 连条件都不会再检查。
        // 若错误地把第一个 continue 换成 break，已处理数会从 4 降为 2。

        int accepted = 0;
        for (int order = 1; order <= 8; order++) {
            if (order == 3) {
                System.out.println("跳过取消单 3");
                continue;
            }
            if (order == 6) {
                System.out.println("收到停单信号 6");
                break;
            }
            accepted++;
            System.out.println("处理订单 " + order);
        }
        System.out.println("合计 " + accepted); // 1、2、4、5
    }
}
