package learn.c06.s03;

import java.util.*;
import java.lang.ref.*;
import java.lang.management.*;

// 06.03 / 01　根目录执行 sh 脚本/运行.sh 06 03 01。
// 对照主例 运行指标.java，这次只看“堆与非堆”。
/** 同一个进程能读出哪些内存区域？ */
public class 示例01_堆与非堆 {
    public static void main(String[] args) throws Exception {
        // HeapMemoryUsage 描述堆，NonHeapMemoryUsage
        // 描述虚拟机管理的部分非堆区域。max=-1 表示没有定义上界，不能参与普通求和。
        // 即使两个上界都存在，相加也不能得到系统工具中此刻的驻留内存。

        // 堆和非堆分别取样。max 等于 -1 表示未定义上限，不能拿它减 used。
        // 这里也没有测量整个进程在操作系统中的物理内存占用。
        var bean = ManagementFactory.getMemoryMXBean();
        var heap = bean.getHeapMemoryUsage();
        var nonHeap = bean.getNonHeapMemoryUsage();
        System.out.println("堆已用 " + heap.getUsed());
        System.out.println("非堆已用 " + nonHeap.getUsed());
        // 两者相加仍不能代表操作系统报告的驻留内存。
        System.out.println("非堆上限是否已定义 " + (nonHeap.getMax() >= 0));
    }
}
