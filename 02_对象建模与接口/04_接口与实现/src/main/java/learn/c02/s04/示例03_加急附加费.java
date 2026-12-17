package learn.c02.s04;
import static learn.c02.s04.配送接口.*;

// 02.04 / 03　根目录执行 sh 脚本/运行.sh 02 04 03。
// 本节的共用定义在 配送接口.java。按住 Ctrl 或 ⌘ 点击用到的类型可以查看实现。
public class 示例03_加急附加费 {
    public static void main(String[] args) {
        // 比较 0、1、4 千克。加急只在确有包裹时加收 5 元。负重量统一在 quote 入口拒绝。
        // 示例只使用日常小重量，扩展到大宗运输时需要考虑整数容量与更细的重量单位。
        Shipping standard = new ByWeight();
        Shipping[] choices = {standard, new Pickup(), new Express(5)};
        // 03 比较空包裹、首公斤和更重的包裹。
        for (int kg : new int[]{0, 1, 4}) {
            System.out.println("03 " + kg + "kg 快递=" + quote(standard, kg)
                    + " 加急=" + quote(choices[2], kg));
        }
    }
}
