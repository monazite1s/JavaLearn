package learn.c03.s05;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

// 03.05 / 02　sh 脚本/运行.sh 03 05 02
// 栈和队列描述“下一次轮到谁”。Deque 是两端都能操作的接口，ArrayDeque 用数组实现它。
// 用同一个容器装 [输入, 加粗, 变色]。反向撤销先撤变色，重放却要先输入。
// 用 addLast 统一进尾端，出队改动一个位置就能切换规则。
public class 示例02_撤销与事件回放 {
    static List<String> drain(List<String> events, boolean undo) {
        Deque<String> deque = new ArrayDeque<>();
        for (String event : events) deque.addLast(event);
        List<String> result = new ArrayList<>();
        while (!deque.isEmpty()) {
            // 后进先出 LIFO 在同一端取，先进先出 FIFO 从另一端取。
            // peekFirst 只看不删，若在这里误用它，队列长度始终不变，循环无法结束。
            result.add(undo ? deque.removeLast() : deque.removeFirst());
        }
        return result;
    }

    public static void main(String[] args) {
        var events = List.of("输入", "加粗", "变色");
        System.out.println("撤销 " + drain(events, true));
        System.out.println("回放 " + drain(events, false));
        // 对空队列 removeFirst 抛 NoSuchElementException，pollFirst 返回 null。
        // ArrayDeque 不接收 null 元素，因而这个返回值能明确表示暂时没有事件。
        // 若有多个线程共同消费，检查再删除分成了两步，需另选线程安全方案，见 05.03。
        System.out.println("空队列 " + new ArrayDeque<String>().pollFirst());
    }
}
