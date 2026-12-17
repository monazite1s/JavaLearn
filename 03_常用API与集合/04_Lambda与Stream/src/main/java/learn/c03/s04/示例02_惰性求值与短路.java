package learn.c03.s04;

import java.util.List;
import java.util.ArrayList;
import java.util.function.Predicate;
import java.util.function.Function;
import java.util.stream.Stream;
import static learn.c03.s04.流式处理.*;

// 03.04 / 02　根目录执行 sh 脚本/运行.sh 03 04 02。
// 本节的共用定义在 流式处理.java。按住 Ctrl 或 ⌘ 点击用到的类型可以查看实现。
public class 示例02_惰性求值与短路 {
    public static void main(String[] args) {
        // 刚创建 matches 时 visited 仍是空列表。
        // 执行 findFirst 才依次看到 59 和 60，得到答案后无需再看 85。
        // 这里为展示顺序流的短路行为记录访问过程。
        // 日常业务逻辑应避免依赖中间操作的副作用，也不要把这段记录代码直接改为并行流。
        // 02 收集访问记录只用于教学，保持顺序流，观察短路。
        List<Integer> visited = new ArrayList<>();
        Stream<Integer> matches = List.of(59, 60, 85).stream().filter(score -> {
            visited.add(score);
            return score >= 60;
        });
        System.out.println("02 创建流水线后 " + visited);
        // 此处是第一次向上游要值。把 findFirst 换成收集全部结果的 toList，可看到
        // visited 多了 85。每种写法需要重新创建流。
        int first = matches.findFirst().orElse(-1);
        System.out.println("02 首个通过=" + first + " 访问过=" + visited);
    }
}
