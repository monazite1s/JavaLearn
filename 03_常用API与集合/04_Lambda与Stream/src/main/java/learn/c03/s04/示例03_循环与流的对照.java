package learn.c03.s04;

import java.util.List;
import java.util.ArrayList;
import java.util.function.Predicate;
import java.util.function.Function;
import java.util.stream.Stream;
import static learn.c03.s04.流式处理.*;

// 03.04 / 03　根目录执行 sh 脚本/运行.sh 03 04 03。
// 本节的共用定义在 流式处理.java。按住 Ctrl 或 ⌘ 点击用到的类型可以查看实现。
public class 示例03_循环与流的对照 {
    public static void main(String[] args) {
        // byLoop 和 labels 保留原顺序与重复值。
        // ranked 多做去重和自然排序，把数字转成文字放在最后。
        // 若先生成文字，100分可能按字符顺序排在 60分前面。三种方法都没有修改原列表。
        // 03 对比普通循环、等价流水线和加入去重排序的版本。
        List<Integer> scores = List.of(85, 59, 100, 60, 85);
        System.out.println("03 循环 " + byLoop(scores));
        System.out.println("03 流 " + labels(scores));
        System.out.println("03 去重排序 " + ranked(scores));
        System.out.println("03 原始 " + scores);
    }
}
