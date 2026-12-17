package learn.c16.s03;

import java.util.Arrays;
import static learn.c16.s03.尾延迟分析.*;

// 16.03 / 02　根目录执行 sh 脚本/运行.sh 16 03 02。
// 本节的共用定义在 尾延迟分析.java。按住 Ctrl 或 ⌘ 点击用到的类型可以查看实现。
public class 示例02_分位数的下标 {
    public static void main(String[] args) throws Exception {
        // 先把五个数字排好，再用纸算最近秩。数组下标从零开始，所以分位所在的名次还要减一。

        // 五个样本排序后有三个 2、两个 40。0.60 乘 5 恰好等于 3，读取下标 2。
        // 0.61 乘 5 向上取整为 4，读取下标 3。仅改变一点分位参数，结果就从 2 跳到 40。
        // 有限样本下这样的跳变很常见。
        int[] delays = {40, 2, 40, 2, 2};
        Arrays.sort(delays);
        System.out.println("02 排序后=" + Arrays.toString(delays));
        for (double p : new double[]{0.5, 0.6, 0.61, 0.95}) {
            int rank = (int) Math.ceil(delays.length * p);
            System.out.println("02 分位=" + p + " 名次=" + rank
                    + " 下标=" + (rank - 1) + " 耗时=" + percentile(delays, p));
        }
    }
}
