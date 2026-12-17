package learn.c14.s00;

import java.util.concurrent.*;
import java.util.*;

// 14.00　容量为 2 的队列收到 A、B、C 后，谁负责保留尚未入队的 C？
// 在项目根目录运行 sh 脚本/运行.sh 14 00。对应断言在 队列背压测试.java。

// 生产者比消费者快时，队列能撑多久？
// 先不引入中间件。生产者把工作放进有界队列，消费者稍后取走。两边不需要同一时刻都在线程上运行。
// 额外容量能暂时吸收一波突发，但不会改变消费者每秒实际能做多少件事。
//
// 假设容量是 100，从空开始，生产者每秒送入 30 项，消费者每秒只能取走 20 项，忽略瞬时波动，
// 约 10 秒就会填满。继续增大队列只是推迟暴露问题，同时让末尾的任务等待更久。
// 需要从入口减速、增加处理能力或明确拒绝。

/** 队列满了，发送者如何知道哪些订单需要重试？ */
public class 队列背压 {
    private final ArrayBlockingQueue<String> queue;

    队列背压() { this(1); }

    队列背压(int capacity) {
        queue = new ArrayBlockingQueue<>(capacity);
    }

    // 制造积压。生产者一口气提交三笔订单，没有消费者帮忙。A 和 B 依次占满两个名额。
    // C 的 offer 返回 false，因此待重试列表只有 [C]，剩余名额为 0。
    // 1. offer 明确告诉调用者是否入队，失败的订单仍归调用者处理。
    boolean send(String text) {
        return queue.offer(text);
    }

    String receive() {
        return queue.poll(); // 空队列立即返回 null
    }

    // 观察等待。第一次补发最多等待 100 毫秒。因为接收操作还没有执行，空间一直不够，结果仍为 false。
    // 随后 poll 取出 A，队首变成 B。
    // 2. 用一批固定输入制造积压。只保留尚未成功入队的部分。
    List<String> submit(List<String> orders) {
        var rejected = new ArrayList<String>();
        for (String order : orders) {
            if (!send(order)) rejected.add(order);
        }
        return rejected;
    }

    // offer 返回 false 时，元素从未进入队列。submit 把失败项交还调用者。
    // 取走前一项以后，即使出现空位，队列也不会自己重新找到曾经拒绝的元素。
    // retry 仍需传入原内容，并限定最多愿意等待多久。若进程退出，这份内存队列也会消失。
    // 恢复发送。现在重新提交 C，可以占用刚释放的名额。批量取出剩余数据得到 [B, C]，再取返回 null。
    // 把这次结果和先前的 A 拼起来，恰好与输入一致。
    // 3. 消费者腾出空间后补发一次。限制等待，避免无限重试。
    boolean retry(String order) throws InterruptedException {
        return queue.offer(order, 100, TimeUnit.MILLISECONDS);
    }

    List<String> drain() {
        var result = new ArrayList<String>();
        queue.drainTo(result);
        return result;
    }

    public static void main(String[] args) throws Exception {
        var channel = new 队列背压(2);
        var pending = channel.submit(List.of("A", "B", "C"));
        System.out.println("实验1 尚未入队=" + pending + " 剩余名额=" + channel.queue.remainingCapacity());
        System.out.println("实验2 满队重试=" + channel.retry(pending.get(0)));
        System.out.println("  消费首笔=" + channel.receive());
        System.out.println("实验3 补发成功=" + channel.retry(pending.get(0)));
        System.out.println("  后续顺序=" + channel.drain() + " 再取=" + channel.receive());
    }

    // 只打印失败而丢掉原订单会漏单，整批重发又可能重复接收。
    // 等待也不能无限延长，特别是收发在同一线程时，阻塞发送可能让后面的消费永远没有机会执行。
    // 这里的 poll 已经移除了元素，处理失败时队列不会自动撤销取出动作。
    // 自测　将容量调成 3，提交 A 到 D。可先让消费者先取一次再补发。
    // 验收时只有 D 首次失败，后续顺序为 B、C、D。
}
