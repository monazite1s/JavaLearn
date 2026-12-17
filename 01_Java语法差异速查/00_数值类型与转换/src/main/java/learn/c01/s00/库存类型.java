package learn.c01.s00;

// 01.00  单价和件数都在 int 范围内，库存金额为何会变成负数？
// 在项目根目录运行 sh 脚本/运行.sh 01 00。

// 声明的类型和运算的类型分别由谁决定？
// JS 里常用一个 number 覆盖大部分整数和小数。Java 把它分得更细。
// byte、short、int、long 分别给有符号整数 8、16、32、64 位。
// float 和 double 是二进制浮点数。boolean 只有 true 和 false。
// char 保存一个 UTF-16 码元，某些表情需要两个码元。String 则是引用类型。
//
// 还要区分范围和精度。long 能表达的某些大整数传给 JS 的 Number 后会丢精度。
// 接口把很长的标识符传成字符串，可以保留每一位。金额还要约定单位和舍入，见 03.01。

public class 库存类型 {
    public static void main(String[] args) {
        // 01. 声明时写明类型。库存以后会变，示例中的单价保持不变。
        String title = "Java 入门";
        int left = 10;
        final int priceInCents = 1990;
        System.out.println(title + " 开店 " + left + " 本");

        // opening 和 left 都存整数值。
        // 卖 3 本再补 5 本后只改变 left，断点处应看到开店 10、现存 12。
        // 02. 每次都用当前值计算新值。把旧值存入另一个变量，便于回看。
        int opening = left;
        left = left - 3;
        System.out.println("卖出后 " + left);
        left += 5;
        System.out.println("补货后 " + left + "，开店时 " + opening);

        // 编译器先看操作数决定加法、乘法在哪种类型里完成，最后才把结果交给左边。
        // 两个 int 相乘保留低 32 位。30 亿超过 int 最大值，按有符号数解释就成了
        // 3000000000 减 4294967296。转成 long 只能保留这个已经算错的值。
        // 03. 先把一个操作数提升到 long，乘法就会使用 long 计算。
        long value = inventoryValue(left, priceInCents);
        System.out.println("库存金额 " + value + " 分");
        System.out.println("12 本订单 " + canShip(left, 12));
        System.out.println("13 本订单 " + canShip(left, 13));
    }

    static long inventoryValue(int quantity, int cents) {
        // JS 的 number 能精确表示 30 亿。
        // Java 两个 int 先相乘，超过 2147483647 就会溢出。
        // 写成 (long) (quantity * cents) 已经晚了，括号先算出 -1294967296。
        // 先把一个操作数提升到 long，另一个也会参与长整型运算。
        return (long) quantity * cents;
    }

    static boolean canShip(int left, int requested) {
        // 在此断点比较两次调用。left 同为 12，requested 分别为 12、13。前者恰好能发货，后者库存不足。
        return requested > 0 && requested <= left;
    }

    // 自测　直接在测试里计算 inventoryValue(100_000, 30_000)，改动强转位置前后分别应得 3000000000 和 -1294967296。
}
