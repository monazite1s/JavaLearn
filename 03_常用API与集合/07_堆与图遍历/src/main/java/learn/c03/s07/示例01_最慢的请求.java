package learn.c03.s07;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.PriorityQueue;

// 03.07 / 01　sh 脚本/运行.sh 03 07 01
// 这里的堆是一种数据结构，与 JVM 里分配对象的堆内存是两个概念。
// 用数组表示完全二叉树，依次填满上层，再从左向右填最后一层。下标 i 的孩子在
// 2*i+1 和 2*i+2。最小堆要求父节点不大于孩子，沿任何一条路径向下都不会变小。
// 兄弟之间没有这样的要求，故只能保证根最小，不能把遍历顺序当成从小到大。
public class 示例01_最慢的请求 {
    static List<Integer> slowest(List<Integer> millis, int k) {
        if (k < 0) throw new IllegalArgumentException("k 不能为负");
        if (k == 0) return List.of();
        var keep = new PriorityQueue<Integer>();
        for (int ms : millis) {
            // 新数先补到末端，若比父节点小就往上交换。移动步数受树高限制。
            keep.offer(ms);
            // 超出 k，移走最小的根。堆用末项补根，再和较小的孩子比较，向下恢复约束。
            // 归纳检查　此前已经保留最慢的 k 项，新来一项，丢掉这 k+1 项里的最小值即可。
            if (keep.size() > k) keep.poll();
        }
        // poll 每次取出当前最小值，全部取出才是升序，最后反转得最慢优先。
        // 若只要知道入选门槛，候选足够时读 peek 即可，不必破坏这个堆。
        List<Integer> result = new ArrayList<>();
        while (!keep.isEmpty()) result.add(keep.poll());
        Collections.reverse(result);
        return result;
    }

    public static void main(String[] args) {
        var samples = List.of(40, 5, 70, 60);
        // k=2。先留 40，再留 5 和 40。70 进来淘汰 5，60 进来淘汰 40。
        // 这里按前缀重算只为展示中间状态，实际只需调用一次 slowest(samples, 2)。
        for (int n = 1; n <= samples.size(); n++) {
            System.out.println("已读 " + n + " 条，保留 " + slowest(samples.subList(0, n), 2));
        }
    }
}
