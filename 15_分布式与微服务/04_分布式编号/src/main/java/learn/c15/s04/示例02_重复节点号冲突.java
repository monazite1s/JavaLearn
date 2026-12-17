package learn.c15.s04;

import java.util.HashSet;

// 15.04 / 02　根目录执行 sh 脚本/运行.sh 15 04 02。
// 对照主例 分布式编号.java，这次只看“重复节点号冲突”。
public class 示例02_重复节点号冲突 {
    public static void main(String[] args) throws Exception {
        // HashSet 在这里充当冲突探测器。六次调用原本希望得到六个不同值。
        // 若集合大小只有 3，要先查生成器的输入是否完全相同，给各自的方法再加锁也无法协调两个独立实例。

        // 两个生成器独立维护序号。如果节点和毫秒都一样，两个序列就从相同起点出发，发出的六个编号经集合去重只剩三个。
        // 两个独立生成器在同一毫秒各发三次，比较去重后的数量。
        for (int secondNode : new int[]{1, 2}) {
            var ids = new HashSet<Long>();
            var first = new 分布式编号.Generator(1);
            var second = new 分布式编号.Generator(secondNode);
            for (int i = 0; i < 3; i++) {
                ids.add(first.next(7));
                ids.add(second.next(7));
            }
            System.out.printf("节点 1 和 %d 共发 6 个，不重复的有 %d 个%n", secondNode, ids.size());
        }
    }
}
