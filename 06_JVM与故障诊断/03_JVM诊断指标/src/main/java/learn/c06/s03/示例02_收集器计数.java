package learn.c06.s03;

import java.util.*;
import java.lang.ref.*;
import java.lang.management.*;

// 06.03 / 02　根目录执行 sh 脚本/运行.sh 06 03 02。
// 对照主例 运行指标.java，这次只看“收集器计数”。
/** 如何查看当前 JVM 报告的回收次数？ */
public class 示例02_收集器计数 {
    public static void main(String[] args) throws Exception {
        // 这些计数是进程启动后的累计值。要分析某次请求附近的压力，应在同一进程、同一收集器的前后两次采样间求差，
        // 不能把累计时长当成本次暂停。

        // getCollectionCount 返回该收集器累计执行的次数，0 表示此时尚无记录，-1 代表未定义。
        // 间隔取样求差之前先确认来自同一 JVM、同一个收集器。
        for (var collector : ManagementFactory.getGarbageCollectorMXBeans()) {
            long count = collector.getCollectionCount();
            // 未定义的计数不能当成从未发生回收。
            System.out.println(collector.getName() + " 次数=" + (count < 0 ? "未知" : count));
            System.out.println("关联内存池 " + Arrays.toString(collector.getMemoryPoolNames()));
        }
    }
}
