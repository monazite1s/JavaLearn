package learn.c13.s02;

import java.util.concurrent.atomic.AtomicInteger;
import static learn.c13.s02.缓存故障.*;

// 13.02 / 01　根目录执行 sh 脚本/运行.sh 13 02 01。
// 本节的共用定义在 缓存故障.java。按住 Ctrl 或 ⌘ 点击用到的类型可以查看实现。
public class 示例01_短暂缓存空值 {
    public static void main(String[] args) throws Exception {
        // 编号 7 在第 0 秒没有内容，第 1 秒已经新建。
        // 空结果缓存 5 秒，可以省下重复查询，却也让前几次读者看不到新内容。
        // 测试中的 invalidate 展示主动刷新办法，数据源创建成功后删除旧条目。
        缓存故障 cache = new 缓存故障();
        AtomicInteger reads = new AtomicInteger();
        for (int now : new int[]{0, 1, 4, 5, 6}) {
            // 数据源在第 1 秒新建了记录，但旧空结果还有一段有效期。
            var value = cache.get(7, now, id -> {
                reads.incrementAndGet();
                return now == 0 ? null : "Java";
            });
            System.out.println("01 秒=" + now + " 返回=" + value.orElse("空") + " 查询次数=" + reads.get());
        }
    }
}
