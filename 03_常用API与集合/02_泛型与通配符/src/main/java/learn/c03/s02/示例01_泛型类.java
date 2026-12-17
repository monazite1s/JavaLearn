package learn.c03.s02;

import java.util.List;
import java.util.ArrayList;
import static learn.c03.s02.泛型复制.*;

// 03.02 / 01　根目录执行 sh 脚本/运行.sh 03 02 01。
// 本节的共用定义在 泛型复制.java。按住 Ctrl 或 ⌘ 点击用到的类型可以查看实现。
public class 示例01_泛型类 {
    public static void main(String[] args) {
        // 对照 Box 类，把 T 想象成 String。replace 先保存旧值，再写入新值，最后返回原来的茶。
        // 第二个盒子存 Integer，参与加法时会自动拆成 int。泛型类型实参不能直接写基本类型 int。
        // 01 相同的类，不同的类型实参。读取时无需强制转换。
        Box<String> tag = new Box<>("茶");
        Box<Integer> count = new Box<>(3);
        String previous = tag.replace("咖啡");
        System.out.println("01 旧值=" + previous + " 新值=" + tag.get());
        System.out.println("01 数量加一=" + (count.get() + 1));
    }
}
