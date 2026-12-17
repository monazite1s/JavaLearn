package learn.c02.s04;
import static learn.c02.s04.配送接口.*;

// 02.04 / 01　根目录执行 sh 脚本/运行.sh 02 04 01。
// 本节的共用定义在 配送接口.java。按住 Ctrl 或 ⌘ 点击用到的类型可以查看实现。
public class 示例01_接口参数 {
    public static void main(String[] args) {
        // 把 standard 和 pickup 代入同一个接口参数。
        // quote 只能依赖 Shipping 对外承诺的方法，不需要先用 instanceof
        // 列举每种配送方式。换一种实现后，参数的声明和调用者都可以保留。

        // quote 的第一个参数声明为 Shipping，因此既能传快递也能传自提。
        // 4 千克时分别得到 12 和 0。调用方无需知道实现类有没有字段，甚至不用知道公式。
        // 01 同一个调用点接收不同的实现。
        Shipping standard = new ByWeight();
        Shipping pickup = new Pickup();
        System.out.println("01 快递 " + quote(standard, 4));
        System.out.println("01 自提 " + quote(pickup, 4));
    }
}
