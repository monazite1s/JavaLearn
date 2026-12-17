package learn.c13.s01;

import static learn.c13.s01.缓存命中.*;

// 13.01 / 01　根目录执行 sh 脚本/运行.sh 13 01 01。
// 本节的共用定义在 缓存命中.java。按住 Ctrl 或 ⌘ 点击用到的类型可以查看实现。
public class 示例01_相同参数与不同参数 {
    public static void main(String[] args) throws Exception {
        // run 每次建立独立的 临时缓存服务 和应用上下文。
        // 输入 42、42 时第二次直接命中，失效后真实方法才执行第二次。
        // 输入 42、7 时两个键各需要一次查询，再清掉 42 重新读取，于是得到 42@3。
        // 不能把这里的次数理解成每本书单独的访问次数。
        for (int other : new int[]{42, 7}) {
            // 每次 run 都打开新容器，计数从零开始。
            Reads trace = run(42, other);
            System.out.println("01 第二个编号=" + other + " 第一次=" + trace.first()
                    + " 第二次=" + trace.second() + " 删除后=" + trace.afterEviction());
        }
    }
}
