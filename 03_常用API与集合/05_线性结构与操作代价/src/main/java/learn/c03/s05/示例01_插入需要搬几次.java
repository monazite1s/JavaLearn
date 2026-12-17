package learn.c03.s05;

import java.util.Arrays;
import java.util.List;

// 03.05 / 01　sh 脚本/运行.sh 03 05 01
// 这是让搬移次数可见的教学模型。实际使用 ArrayList，不把这里的翻倍策略当成 JDK 契约。
// size 是已装入的元素数，capacity 是能容纳多少个引用。new String[4] 有四个槽，
// 只放了 A、B、C 时 size 仍是 3。复制数组搬的是引用，不会重新构造三个字符串。
public class 示例01_插入需要搬几次 {
    record Snapshot(List<String> values, int capacity, int copied, int shifted) {}

    static Snapshot insert(List<String> source, int capacity, int index, String value) {
        int size = source.size();
        if (capacity < size) throw new IllegalArgumentException("容量装不下输入");
        if (index < 0 || index > size) throw new IndexOutOfBoundsException(index);
        String[] slots = source.toArray(new String[capacity]); // 准备实验现场，计数从这里之后开始

        int copied = 0;
        if (size == capacity) {
            // 数组长度固定。写满以后要申请更大的数组并复制旧内容，再让 slots 指向它。
            // 旧容量为 0 时单纯乘二永远是 0，所以第一次至少留一个槽。
            slots = Arrays.copyOf(slots, Math.max(1, capacity * 2));
            copied = size;
        }

        // [A,B,C,_] 在 1 插 X。先把 C 写到 3，再把 B 写到 2，最后才覆盖 1。
        // 如果正着从 1 开始，第一次写入就把尚未读取的 C 覆盖了，结果会出现两个 B。
        int shifted = 0;
        for (int i = size; i > index; i--) {
            slots[i] = slots[i - 1];
            shifted++;
        }
        slots[index] = value;
        // 为了观察结果才制作快照。计数不包含准备和展示，也不能拿此方法计时推断 JDK 性能。
        return new Snapshot(Arrays.asList(slots).subList(0, size + 1), slots.length, copied, shifted);
    }

    public static void main(String[] args) {
        List<String> tabs = List.of("A", "B", "C");
        System.out.println("中间插入 " + insert(tabs, 4, 1, "X"));
        System.out.println("末尾追加 " + insert(tabs, 4, 3, "X"));
        // 对照同样已满的数组，末尾插入只需扩容，无需腾出位置。
        System.out.println("写满追加 " + insert(tabs, 3, 3, "X"));

        // 先手算一个同时发生两种动作的输入。容量 3 已装满 [A,B,C]，在头部插 X。
        // 扩容先把 A、B、C 复制到新数组，copied=3。
        // 再在新数组里把 C、B、A 各向右移动一格，shifted=3。
        // 三次搬移的目标下标依次是 3、2、1，元素移动方向却是向右。
        System.out.println("写满头插 " + insert(tabs, 3, 0, "X"));

        // 为何尾部追加是摊还 O(1)？从容量 1 开始，连续追加到 8 个时，扩容共复制
        // 1+2+4=7 个引用，另有 8 次写入。到 16 个时总复制数为 15。
        // 总工作随元素数线性增长，平摊下来每次是常数量级。恰逢扩容的那一次仍可能很慢。
    }
}
