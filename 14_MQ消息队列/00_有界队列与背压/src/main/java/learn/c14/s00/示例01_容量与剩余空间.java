package learn.c14.s00;

import java.util.concurrent.*;

// 14.00 / 01　根目录执行 sh 脚本/运行.sh 14 00 01。
// 对照主例 队列背压.java，这次只看“容量与剩余空间”。
/** 容量用完之后，原先的队首还在吗？ */
public class 示例01_容量与剩余空间 {
    public static void main(String[] args) throws Exception {
        // remainingCapacity 是当前时刻的观察值。
        // 多生产者条件下，看到还有空位也不能替代 offer 自身的成功返回。

        // 前两次 offer 成功后剩余容量为 0，第三次写 C 才会返回 false。
        // peek 只看队首，poll 会移走 A 并空出一个位置。
        var queue = new ArrayBlockingQueue<String>(2);
        for (String order : new String[]{"A", "B", "C"}) {
            boolean accepted = queue.offer(order);
            System.out.println(order + " 接收=" + accepted + " 剩余=" + queue.remainingCapacity());
        }
        System.out.println("只看队首=" + queue.peek() + " 数量=" + queue.size());
        System.out.println("取走队首=" + queue.poll() + " 数量=" + queue.size());
    }
}
