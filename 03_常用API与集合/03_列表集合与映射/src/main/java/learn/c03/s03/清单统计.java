package learn.c03.s03;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;

// 03.03　怎样同时保留首次出现的顺序、去掉重复项并统计频次？
// 在项目根目录运行 sh 脚本/运行.sh 03 03。对应断言在 清单统计测试.java。

// 先选能回答问题的接口，再选它的存储结构
// 数组有固定长度，List 约定按位置访问，Set 约定元素不重复，Queue
// 描述等待处理的元素怎样出队。这三类集合都能作为 Collection 遍历。
// Map 把一个键关联到一个值，自成另一支。要遍历映射，可以分别取 keySet、values 或
// entrySet。一个 Entry 同时带着键和值。
//
// 把扫码记录 [茶, 水, 茶, 奶] 当成事件流。若问题是第三次扫了什么，就必须保留位置。
// 若只关心出现过几种，处理到第二个茶时就可以丢掉这次重复。
// 如果还要件数，键依旧只有一个茶，但关联的值从 1 改成 2。去重以后再计数已无法恢复原始数据。
//
// List 是接口，所以同样的 get(i) 既能发给 ArrayList，也能发给
// LinkedList。前者按下标找到引用，后者要从更近的一端沿节点走。
// 代码都能跑，处理一万条数据时可能相差很大。接着读 03.05 的搬移过程和 03.06 的查找过程。

public class 清单统计 {
    public static void main(String[] args) {
        // 想单独看某一步，可以直接运行对应示例的 main。
        示例01_列表删除.main(args);
        示例02_集合去重.main(args);
        示例03_映射与计数.main(args);
    }

    // 为什么 LinkedHashSet 能保留首次顺序？哈希和相等判断负责找元素，
    // 另一条链记录首次插入的前后关系。第三次扫码又是茶，add 返回 false，
    // 茶仍排在水前面。普通 HashSet 也能去重，却没有迭代顺序保证。
    // List.copyOf 按迭代顺序取出元素交给调用者，得到不可修改的列表。
    // 若只想返回 Set 并改用 Set.copyOf，即便输入有序，返回的 Set 也不承诺保留这个次序。
    static List<String> distinct(List<String> items) {
        return List.copyOf(new LinkedHashSet<>(items));
    }

    // 声明返回 Map，调用者可以按键取件数。实际创建 LinkedHashMap，
    // 用默认的插入顺序使茶排在水前。Map.equals 只比较键值关系，
    // 所以测试里还会把 keySet 转成列表，单独核对顺序。
    static Map<String, Integer> count(List<String> words) {
        Map<String, Integer> totals = new LinkedHashMap<>();
        for (String word : words) {
            // 第一次见茶，默认值 0 只交给 previous，表里还没有这个键。
            // 第三次扫码再次遇到茶，查得 1。put 覆盖成 2，键的数量不变。
            int previous = totals.getOrDefault(word, 0);
            totals.put(word, previous + 1);
        }
        return totals;
    }

    // 自测　查找未出现的咖啡，期望件数为 0。
    // 检查查询前后 Map 的 size 都是 3，验证默认值不会自动写入。
}
