package learn.c03.s06;

import java.util.HashMap;
import java.util.Map;

// 03.06 / 01　sh 脚本/运行.sh 03 06 01
// TS 里 new Map().set({id: 1}, "A").get({id: 1}) 得不到 A，两个对象身份不同。
// Java 的普通类默认也沿用 Object 的身份相等。record 自动生成基于组成字段的 equals。
// HashMap 还要先用 hashCode 缩小候选范围。相等的键必须有相同的哈希值，逆命题不成立。
public class 示例01_碰撞与覆盖 {
    record Key(int id) {
        // 为了保证实验必然发生碰撞，故意让所有 id 都进同一候选范围。
        // 这满足相等键哈希相同的约束，但失去了良好的分布，实际项目别这样实现。
        @Override public int hashCode() { return 7; }
    }

    public static void main(String[] args) {
        Map<Key, String> names = new HashMap<>();
        Key a = new Key(1);
        Key b = new Key(2);
        Key again = new Key(1);
        System.out.println("同一对象 " + (a == again) + "，同一键 " + a.equals(again));

        // 第一步　用哈希选择一个候选区，常称为桶。第一次写入没有旧值。
        // 第二步　b 与 a 的哈希都是 7，定位到同一桶。id 不同导致 equals 为 false，保留两项。
        // 第三步　again 和 a 虽来自两次 new，但 id 相同，put 更新原映射并返回旧值。
        names.put(a, "初稿");
        names.put(b, "另一个文件");
        System.out.println("碰撞后大小 " + names.size());
        String old = names.put(again, "修订");
        System.out.println("覆盖前 " + old + "，现在 " + names.get(a) + "，大小 " + names.size());

        // 若把可修改的 id 用作哈希依据，插入后改 id，查询时可能沿新哈希去找旧位置的键。
        // 映射不会监听字段变化并自动搬家。让参与 equals 和 hashCode 的内容在存放期间保持不变。
        // record 的字段引用不能重新赋值，但若字段是可变 List，修改内部元素仍可能改变哈希。
    }
}
