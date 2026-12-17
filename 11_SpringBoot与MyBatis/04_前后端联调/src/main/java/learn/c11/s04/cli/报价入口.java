package learn.c11.s04.cli;

// 01. 购物车里有两件茶，每件 19.90 元。先在 IDEA 运行本类的 main，核对 3980 分。
//     按调用顺序读 main → Integer.parseInt → subtotal，试着找出“格式错误”和“数量越界”分别停在哪一步。
public class 报价入口 {
    // 02. static 让同一个类共享一份单价，final 让它赋值后不能再改。1990L 中的 L 指定 long 整数。
    //     接口约定用分，避免用二进制小数直接算人民币。long 乘 int 得到 long，仍有上限，本例最大 1990 × 99。
    private static final long UNIT_PRICE_CENTS = 1990L;

    // 03. 字符串 "0" 可以正确解析成整数。此时格式已过关，购物车仍不接受数量为 0 的商品。
    //     在下一行 if 打断点。参数 0 会到这里，参数 2.5 到不了，区别在 main 中的转换。
    static long subtotal(int quantity) {
        if (quantity < 1 || quantity > 99) {
            throw new IllegalArgumentException("数量必须在 1 到 99 之间");
        }
        return UNIT_PRICE_CENTS * quantity;
    }

    // 04. Java 17 启动这个类时，JVM 可以直接调用 static 方法，无需先 new 一个报价入口。
    //     args 类似 Node 的 process.argv.slice(2)，只含传给程序的参数。本节 Maven 命令没传参数，使用演示值。
    public static void main(String[] args) {
        String raw = args.length == 0 ? "2" : args[0];
        // 05. JS 的 parseInt("2.5", 10) 能读出前缀 2。Integer.parseInt 要求整个文本能表示一个 int。
        //     传 "2.5" 会抛 NumberFormatException，执行到这里就停止。若只看最后金额，两种输入故障就容易混淆。
        int quantity = Integer.parseInt(raw);
        // 06. 两个 %d 依次接收数量和小计，%n 按当前系统换行。把参数改成 3，应看到 TEA × 3 = 5970 分。
        System.out.printf("TEA × %d = %d 分%n", quantity, subtotal(quantity));
    }
}
