package learn.c01.s02;

// 01.02  选读。熟悉循环可直接跳到方法重载。这里只关注闭区间和计数器类型。
// 在项目根目录运行 sh 脚本/运行.sh 01 02。

// 已熟悉循环时，只核对 Java 的三个边界
// 用 0 或空字符串当判断条件在 Java 中无法编译，要明确比较。
// for 的初始化只执行一次，之后按条件、循环体、更新、再判断推进。
// 普通 for 里的 continue 会进入更新部分，while 中跳过手写的更新却可能永远无法退出。
//
// 本例用 5 和 6 检查右端点。小于等于 5 的正偶数是 2、4，合计 6。
// 上限为 6 时再纳入一个 6，结果为 12。只用奇数上限无法识别误写成严格小于的错误。
//
// 可直接跳过图形练习。读后端代码时更值得注意的是循环里有没有提前 return，失败时跳过的是当前记录、
// 整个循环，还是整个方法。

public class 流程演示 {
    public static void main(String[] args) {
        // 01. 先追踪每轮变化，再对照不打印过程的计算方法。
        int sum = 0;
        for (int i = 1; i <= 6; i++) {
            int before = sum;
            if (i % 2 == 0) sum += i;
            System.out.println("i=" + i + "  " + before + " -> " + sum);
        }

        // 02. 只改变上限。5 和 6 的差别刚好能检验是否包含右端点。
        System.out.println("上限 5 得 " + sumEven(5));
        System.out.println("上限 6 得 " + sumEven(6));

        // 03. 外层固定行，内层从第 1 列走到当前行。
        for (int row = 1; row <= 9; row++) {
            System.out.println(productRow(row));
        }
    }

    static long sumEven(int limit) {
        long sum = 0;
        // 为何索引用 long？当上限为 Integer.MAX_VALUE，最大的偶数再加 2 会超过 int 上限。
        // 若索引溢出到负数，循环可能一直满足条件。用 long 可以表示刚好跨过上限的下一个偶数。
        // 从 2 开始，每次走两格，直接跳过所有奇数。
        for (long i = 2; i <= limit; i += 2) sum += i;
        return sum;
    }

    static String productRow(int row) {
        // 这里只拼接很短的一行。String 不可变，频繁拼接大量数据时应比较 StringBuilder 的效果。
        String line = "";
        for (int col = 1; col <= row; col++) {
            if (col > 1) line += "  ";
            line += col + "×" + row + "=" + col * row;
        }
        return line;
    }

    // 自测　把 <= 改成 <。sumEven(5) 仍是 6，sumEven(6) 会由 12 降到 6。
}
