package learn.c05.s03;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;

// 05.03 / 03　sh 脚本/运行.sh 05 03 03
// 浏览器连续触发事件，服务端每次只能写一个文件。若生产者始终比消费者快，
// 无限排队只是把压力变成不断增长的内存占用。把“接纳不了”传回上游，才有机会减速。
// 这里故意在同一线程交替扮演两方，保证队满时机。真实并发的移交在 14.00 继续。
public class 示例03_有界队列与背压 {
    record Transfer(boolean accepted, boolean busy, String first, boolean retry, String second) {}

    static Transfer inspect() throws InterruptedException {
        BlockingQueue<String> pending = new ArrayBlockingQueue<>(1);
        boolean accepted = pending.offer("A");  // offer 一次原子尝试，无须先查剩余容量
        boolean busy = !pending.offer("B");     // 已满，立即得到 false，B 并没有被保存
        String first = pending.poll(1, TimeUnit.SECONDS); // 取走 A，空出容量
        boolean retry = pending.offer("B");     // 只有调用方仍保留 B 才能重试
        String second = pending.poll();         // 队列若为空，返回 null
        return new Transfer(accepted, busy, first, retry, second);
    }

    public static void main(String[] args) throws Exception {
        System.out.println(inspect());
        // put 会在队满时等待，take 会在空队列等待。若第二次写入改成 put，
        // 在同一线程里就永远走不到后面的消费。实际可设等待时限，超时后返回明确的繁忙结果。
    }
}
