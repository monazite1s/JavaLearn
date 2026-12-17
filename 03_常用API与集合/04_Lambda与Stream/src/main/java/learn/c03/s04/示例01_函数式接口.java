package learn.c03.s04;

import java.util.List;
import java.util.ArrayList;
import java.util.function.Predicate;
import java.util.function.Function;
import java.util.stream.Stream;
import static learn.c03.s04.流式处理.*;

// 03.04 / 01　根目录执行 sh 脚本/运行.sh 03 04 01。
// 本节的共用定义在 流式处理.java。按住 Ctrl 或 ⌘ 点击用到的类型可以查看实现。
public class 示例01_函数式接口 {
    public static void main(String[] args) {
        // 59 分没有达标，仍然可以被格式化成“59分”。这说明判断与格式化各自独立。
        // 观察 60 分的边界，再对照 labels，那里先过滤，所以未达标的值不会参与后面的转换。
        // 01 把判断和转换当成两个可以独立调用的行为。
        Predicate<Integer> passed = score -> score >= 60;
        Function<Integer, String> label = score -> score + "分";
        for (int score : List.of(59, 60, 85)) {
            System.out.println("01 " + score + " 通过=" + passed.test(score)
                    + " 标签=" + label.apply(score));
        }
    }
}
