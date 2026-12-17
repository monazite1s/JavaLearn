package learn.c16.s03;

import java.util.List;
import java.util.HashSet;
import static learn.c16.s03.尾延迟分析.*;

// 16.03 / 01　根目录执行 sh 脚本/运行.sh 16 03 01。
// 本节的共用定义在 尾延迟分析.java。按住 Ctrl 或 ⌘ 点击用到的类型可以查看实现。
public class 示例01_命中率与冷启动 {
    public static void main(String[] args) throws Exception {
        // 手算 A、B、A、A、B。前两次为首次访问，后面三次命中。命中率应为 3/5 即 0.6。
        // 若先让两个 int 做完整数除法再转成 double，计算结果会误报为 0.0。

        // 按 A、B、A、A、B 的顺序记录。前两个键第一次出现，剩下三次命中，得到 3 除以 5 即 0.6。
        // 关注 simulate 中转为 double 的位置，若两个整数先相除就会丢掉小数。
        var keys = new HashSet<String>();
        var requests = List.of("A", "B", "A", "A", "B");
        int hits = 0;
        for (String key : requests) {
            boolean hit = !keys.add(key);
            if (hit) hits++;
            System.out.println("01 键=" + key + " 命中=" + hit + " 累计命中=" + hits);
        }
        System.out.println("01 开启缓存 " + simulate(requests, true));
    }
}
