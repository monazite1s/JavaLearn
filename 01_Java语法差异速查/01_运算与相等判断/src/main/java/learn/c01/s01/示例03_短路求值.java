package learn.c01.s01;

/** 哪些表达式会被跳过？ */
public class 示例03_短路求值 {
    static boolean divides(int size) {
        System.out.println("正在计算 14 % " + size);
        // 这里没有单独保护 size。若把调用处的短路 && 换成 &，就会进入 divides(0)
        // 并在这一行抛 ArithmeticException。
        return 14 % size == 0;
    }

    public static void main(String[] args) {
        // 不急着看最后几个 true 或 false，先数“正在计算”打印了几次。
        // size=0 时 && 左边已经失败，危险的取余不会运行。size=7 时 && 才需要右边。
        // 最后一个 || 的左边已经成功，所以总共只打印一次。

        int size = 0;
        System.out.println(size > 0 && divides(size));  // 不进入 divides
        size = 7;
        System.out.println(size > 0 && divides(size));  // 进入一次
        System.out.println(size > 0 || divides(size));  // 左边已为真
    }
}
