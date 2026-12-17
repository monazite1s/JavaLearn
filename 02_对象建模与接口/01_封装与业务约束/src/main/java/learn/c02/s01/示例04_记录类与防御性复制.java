package learn.c02.s01;

import java.util.ArrayList;
import java.util.List;

// 02.01 / 04　sh 脚本/运行.sh 02 01 04
// 返回数据时常用 record 声明一组相关的值。编译器生成构造器、访问器、equals、hashCode 和 toString。
// 与 TS 的 readonly 类似，要继续追问被引用的集合是谁在修改。只让字段不能重新赋值还不够。
public class 示例04_记录类与防御性复制 {
    record Shared(List<String> tags) {}

    record Snapshot(List<String> tags) {
        Snapshot {
            // 紧凑构造器中，tags 是传入的参数。执行完这段后编译器再把它赋给字段。
            // copyOf 得到不可修改的列表，之后修改外部 ArrayList 不会改变这份标签。
            // 这里只含不可变 String，若元素本身是可变对象，还要考虑是否复制元素。
            tags = List.copyOf(tags);
        }
    }

    public static void main(String[] args) {
        var input = new ArrayList<>(List.of("Java"));
        var shared = new Shared(input);
        var snapshot = new Snapshot(input);
        input.add("Redis");
        System.out.println(shared.tags());   // 两个位置共用同一个列表，看到 [Java, Redis]
        System.out.println(snapshot.tags()); // 访问器与分量同名，看到 [Java]
        System.out.println(snapshot.equals(new Snapshot(List.of("Java")))); // 按分量比较为 true
    }
}
