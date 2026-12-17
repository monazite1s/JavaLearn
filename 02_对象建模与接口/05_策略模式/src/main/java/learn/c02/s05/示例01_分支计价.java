package learn.c02.s05;
import static learn.c02.s05.结账策略.*;

// 02.05 / 01　根目录执行 sh 脚本/运行.sh 02 05 01。
// 本节的共用定义在 结账策略.java。按住 Ctrl 或 ⌘ 点击用到的类型可以查看实现。
public class 示例01_分支计价 {
    public static void main(String[] args) {
        // 在 payByBranch 内找到三条路径。原价 20 时分别支付 20、15、10。
        // 想象再加入满减，要在这个方法中读取门槛和减免额，还要确保不会漏掉零元下限。
        // 01 先用条件分支，观察每加一种优惠要去哪里修改。
        for (String kind : new String[]{"无", "立减", "半价"}) {
            System.out.println("01 " + kind + " 实付=" + payByBranch(20, kind));
        }
    }
}
