package learn.c01.s03;

/** 为什么进入顺序和返回顺序相反？ */
public class 示例03_递归的进入与返回 {
    // 只用于小整数的调用栈实验。
    static int sum(int n) {
        if (n <= 0) return 0;
        System.out.println("进入 " + n);
        int previous = sum(n - 1);
        int result = n + previous;
        System.out.println("返回 " + n + "，得到 " + result);
        return result;
    }

    public static void main(String[] args) {
        // 进入 4 时还不能完成 4 加上前面三项的运算。到达 0 后返回初值，才依次得到 1、3、6、10。
        // 先下探再返回解释了两组日志顺序相反。每一层都保留自己的 n，绝不共用一个递减变量。

        // 每次递归都会留下一个尚未完成的加法。下探时 n 变小，返回时才取回 previous。
        // 缺少可到达的终止条件会不断积累栈帧。

        System.out.println("最终 " + sum(4));
    }
}
