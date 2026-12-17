package learn.c05.s03;

import java.util.*;
import java.util.concurrent.*;

// 05.03 / 01　根目录执行 sh 脚本/运行.sh 05 03 01。
// 对照主例 并发计数.java，这次只看“首次插入”。
/** merge 遇到空键位会调用合并函数吗？ */
public class 示例01_首次插入 {
    public static void main(String[] args) throws Exception {
        // 两次增量为 2、5。最终销量 7。先预测 lambda 内部的日志会出现几次，再单步执行。
        var sales = new ConcurrentHashMap<String,Integer>();
        for (int amount : List.of(2, 5)) {
            // 把第二个参数读作“本次送入的增量”。合并函数只有在键确实存在时才得到两个值，
            // 第一次插入没有旧值可以相加，所以这两轮只会看到一次函数内部的打印。
            int now = sales.merge("tea", amount, (old, incoming) -> {
                System.out.println("进入合并函数 " + old + " + " + incoming);
                return old + incoming;
            });
            System.out.println("当前销量 " + now);
        }
    }
}
