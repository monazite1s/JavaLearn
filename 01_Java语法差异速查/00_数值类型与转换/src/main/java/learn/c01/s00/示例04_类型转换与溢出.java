package learn.c01.s00;

/** 把结果存进 long 足够避免溢出吗？ */
public class 示例04_类型转换与溢出 {
    public static void main(String[] args) {
        // 先用纸算 100000 × 30000 = 3000000000，已经大于 int 上界。
        // 用 long 接收的两行最终分别打印 -1294967296 与 3000000000。
        // 关键区别是乘号执行之前有没有一个操作数已经是 long。

        int copies = 100_000;
        int cents = 30_000;
        long tooLate = copies * cents;        // 两个 int 先乘，溢出已发生
        long onTime = (long) copies * cents;  // 乘法前提升其中一个操作数
        System.out.println("先乘再提升 " + tooLate);
        System.out.println("先提升再乘 " + onTime);

        // 再换一个完全不同的问题。9.99 强转 int 是丢掉小数部分得到 9。
        // Math.round 按舍入规则得到 10。两种操作不要因为参数相同就互换。
        double measured = 9.99;
        int truncated = (int) measured;       // 向零截断
        System.out.println("强制转换 " + truncated);
        System.out.println("四舍五入 " + Math.round(measured));
    }
}
