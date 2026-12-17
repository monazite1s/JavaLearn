package learn.c03.s02;

import java.util.List;
import java.util.ArrayList;
import static learn.c03.s02.泛型复制.*;

// 03.02 / 03　根目录执行 sh 脚本/运行.sh 03 02 03。
// 本节的共用定义在 泛型复制.java。按住 Ctrl 或 ⌘ 点击用到的类型可以查看实现。
public class 示例03_上下界通配符 {
    public static void main(String[] args) {
        // 来源只需要读，写成 List<? extends T>，读到的值能当作 T 使用。
        // 目标需要接收 T，写成 List<? super T>。
        // 实验把 Integer 追加到已有小数的 Number 列表中。
        // sum 只读数字，所以既能接受整数列表也能接受混合数字列表。
        // 03 Integer 是 Number 的子类，接收方可以比元素类型更宽。
        List<Integer> source = List.of(2, 4);
        List<Number> target = new ArrayList<>();
        target.add(1.5);
        System.out.println("03 复制前=" + target);
        // 目标里先放进了 1.5，说明它有能力保存整数之外的值。
        // 复制只需要保证从来源取出的 2、4 都能安全写入，完全不必承诺目标里的每一项都是整数。
        appendAll(source, target);
        System.out.println("03 复制后=" + target + " 来源=" + source);
        System.out.println("03 两组求和=" + sum(source) + " / " + sum(target));
    }
}
