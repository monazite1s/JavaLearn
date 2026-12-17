package learn.c02.s00;
import static learn.c02.s00.取号窗口.*;

// 02.00 / 03　根目录执行 sh 脚本/运行.sh 02 00 03。
// 本节的共用定义在 取号窗口.java。按住 Ctrl 或 ⌘ 点击用到的类型可以查看实现。
public class 示例03_复制对象状态 {
    public static void main(String[] args) {
        // 把窗口名与当前号码传给另一次 new。此时两台机器字段值相同，身份却不同。副本取到 8 后原件仍停在 7。
        // 这里只复制一个整数和不可变的字符串，若以后增加可变数组字段，还需决定数组是否共用。
        Counter east = new Counter("东窗", 7);
        // 03 用相同字段值再建一个实例，看看它是否仍与原对象联动。
        Counter copy = new Counter(east.name, east.count);
        System.out.println("03 同一对象 " + (copy == east));
        copy.next();
        System.out.println("原件 " + east.describe() + " / 副本 " + copy.describe());
    }
}
