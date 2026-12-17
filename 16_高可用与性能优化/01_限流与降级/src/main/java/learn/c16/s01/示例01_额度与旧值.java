package learn.c16.s01;

import java.util.concurrent.atomic.AtomicInteger;
import static learn.c16.s01.限流降级.*;

// 16.01 / 01　根目录执行 sh 脚本/运行.sh 16 01 01。
// 本节的共用定义在 限流降级.java。按住 Ctrl 或 ⌘ 点击用到的类型可以查看实现。
public class 示例01_额度与旧值 {
    public static void main(String[] args) throws Exception {
        // 同一个窗口最多允许两次回源。之后调用者仍可能收到旧值，只有观察 hits 是否停在 2
        // 才能确认下游没有继续承受请求。把“获得非空返回”和“得到实时结果”分成两项指标。

        // 四次请求都发生在 500 毫秒。进入 read 时先检查额度，再决定要不要调用 source.get。
        // 观察后两次返回虽然仍有值，真实查询数却停在 2。输出中的“缓存”提醒调用方内容可能已经过时。
        AtomicInteger hits = new AtomicInteger();
        Query query = new Query(() -> 500);
        for (int i = 1; i <= 4; i++) {
            String value = query.read(() -> "v" + hits.incrementAndGet());
            System.out.println("01 请求=" + i + " 返回=" + value + " 真实查询=" + hits.get());
        }
    }
}
