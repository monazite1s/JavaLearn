package learn.c03.s05;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

// 03.05　假如要在第 2 个标签页前插入 X，计算机究竟做了哪些事？
// 根目录运行 sh 脚本/运行.sh 03 05。先预测两个变量的打印值，再进示例01。
// 线性指元素排成一列，每个元素至多有一个前驱和一个后继。它说明逻辑关系，
// 没有规定物理布局。List 规定读写位置的方法，具体实现才决定这些方法要走多少步。
public class 线性结构 {
    public static void main(String[] args) {
        List<String> array = new ArrayList<>(List.of("A", "B", "C"));
        List<String> links = new LinkedList<>(array);

        // 01　都是 add(1, "X")，但两个接收者不同。注意 add 插入，set 才是覆盖原值。
        // 一个使用引用数组，给 X 腾出槽位。另一个先沿前后连接找到 B，再把 X 接到 B 前面。
        array.add(1, "X");
        links.add(1, "X");
        System.out.println("同一接口 " + array + " / " + links);

        // 02　get(i) 对数组是按下标直接定位。双向链表从距离较近的一头开始走。
        // 因此循环里每次 links.get(i) 都重新找位置，从头到尾累计是二次量级。
        // 迭代器保存当前位置，增强 for 就能让链表从头到尾只走一遍。
        var cursor = links.listIterator(1);   // 到达 A | X B C 的间隙，定位也有代价
        String current = cursor.next();       // A X | B C
        cursor.remove();                      // 删掉刚经过的 X，游标现在在 A | B C
        System.out.println("游标删除 " + current + " 后 " + links + "，数组仍为 " + array);

        // 03　先拆开数组动作，再看同一组数据怎样形成两条不同的取出规则。
        示例01_插入需要搬几次.main(args);
        示例02_撤销与事件回放.main(args);
    }
}
