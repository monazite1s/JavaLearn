package learn.c03.s04;

import java.util.List;
import java.util.ArrayList;
import java.util.function.Predicate;
import java.util.function.Function;
import java.util.stream.Stream;

// 03.04　filter 和 map 何时执行，为什么要先按数值排序再补上单位？
// 在项目根目录运行 sh 脚本/运行.sh 03 04。对应断言在 流式处理测试.java。

// 一条流水线经过了几次遍历？
// 先分清数据和计算。List 存放元素，可以多次遍历。Stream 连接一组对元素的操作，只能消费一次。
// JavaScript 普通数组的 filter 和 map 各自立即执行并构造新数组。
// 这里仅调用 stream().filter(...).map(...) 时，谓词还没接到第一个数。

// Lambda 是实现函数式接口的一种写法。
// Predicate<Integer> 的 test 接收一个整数并返回布尔值，
// Function<Integer, String> 的 apply 把整数转换成字符串。
// 箭头左侧声明参数，右侧可以是一条表达式，也可以是含有 return 的代码块。
public class 流式处理 {
    public static void main(String[] args) {
        // 想单独看某一步，可以直接运行对应示例的 main。
        示例01_函数式接口.main(args);
        // 观察顺序流 [59, 60, 85]。findFirst 向上游索要一个合格元素，59 被过滤，60
        // 满足条件就结束，85 没有进入谓词。没有任何匹配项时得到空 Optional，orElse(-1)
        // 再提供备用值。若上游多一个 sorted，面对无序输入一般需要先收齐候选项才能确定最小值。
        示例02_惰性求值与短路.main(args);
        示例03_循环与流的对照.main(args);
    }

    static List<String> byLoop(List<Integer> scores) {
        List<String> result = new ArrayList<>();
        for (int score : scores) {
            if (score >= 60) result.add(score + "分");
        }
        return result;
    }

    // Stream 描述从数据源到结果的一系列计算。
    // filter、map、distinct、sorted 都属于中间操作，会返回新的流。
    // findFirst 和 toList 属于终止操作，触发结果计算。
    // 前者只需要第一个匹配项，后者要收集全部结果。
    static List<String> labels(List<Integer> scores) {
        return scores.stream()
                .filter(score -> score >= 60)
                .map(score -> score + "分")
                .toList();
    }

    // 看 ranked 的类型变化。filter 和 distinct 后还是
    // Stream<Integer>，此时 sorted 使用数字顺序。
    // map 之后变成 Stream<String>，若到这一步才排，100分会按首字符排到 60分前面。
    // toList 得到不可修改的列表。若需要继续添加元素，应另外收集到可修改的 ArrayList。
    // 同一条流执行终止操作后不能重复消费。需要第二个结果时从原集合重新调用 stream()。
    // 另一个差别是 Stream.toList() 得到不可修改的列表，
    // 而示例中 byLoop 返回可修改的 ArrayList。两者元素相等不代表允许的后续操作相同。
    static List<String> ranked(List<Integer> scores) {
        return scores.stream()
                .filter(score -> score >= 60)
                .distinct()
                .sorted() // 加单位之前仍按整数大小排序
                .map(score -> score + "分")
                .toList();
    }

    // 自测　把阈值抽成参数，用 89、90、91 测试阈值 90，预期只保留 90分、91分。
    // 不要在多个方法里散落同一个常量。
}
