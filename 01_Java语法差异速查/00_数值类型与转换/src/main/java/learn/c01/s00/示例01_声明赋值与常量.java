package learn.c01.s00;

/** 库存变化时，哪一行会改变变量？ */
public class 示例01_声明赋值与常量 {
    public static void main(String[] args) {
        // 局部变量 stock 只有声明时，编译器要求你先赋值再读取。
        // before = stock 在赋值那一刻复制 10。
        // 后来 stock 变成 7，before 仍是 10。
        // 把第一次打印移到赋值之前，程序会在编译阶段被拒绝。

        // 声明分配了名字。此时直接打印 stock 会编译失败。
        int stock;
        stock = 10;
        System.out.println("首次赋值 " + stock);

        int before = stock;
        stock = stock - 3;
        System.out.println("原值 " + before + "，当前值 " + stock);

        final int boxSize = 6;
        // boxSize = 8; // 取消注释观察 final 变量不能再次赋值的编译错误。
        System.out.println("还差 " + (boxSize * 2 - stock) + " 本凑齐两箱");
    }
}
