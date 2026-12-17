package learn.c01.s01;

// 01.01  为什么把 14 / 6 包进 Math.ceil，结果还是少算了一个箱子？
// 在项目根目录运行 sh 脚本/运行.sh 01 01。

// 先看两个操作数，再判断符号的含义
// 除法要看两边是不是整数。14 / 6 只留下整数商 2，14 % 6 留下 2 本散装。
// 负数时也朝零截断，所以 -7 / 3 得 -2，余数为 -1。
// 需要小数必须让除法发生前就有一边是浮点数。
//
// Java 的 &&、|| 要求布尔条件，结果也是布尔值。不能照搬 JS 的 name || 默认值。
// 左侧已经决定结果时右侧不会运行，所以校验容量大于零应放到取余之前。
// 若改成 &，右侧仍可能执行而触发除零错误。

public class 运费计算 {
    public static void main(String[] args) {
        // 01. 商表示能装满的箱数，余数代表最后一箱需要装的本数。
        int books = 14;
        int capacity = 6;
        System.out.println("整箱 " + books / capacity + "，散装 " + books % capacity);
        System.out.println("需要箱子 " + boxes(books, capacity));

        // 02. 分别打印每个判断的结果，再组合成最终决策。
        int subtotal = books * 800;
        boolean member = true;
        System.out.println("是否达到门槛 " + (subtotal >= 10_000));
        System.out.println("应付 " + total(subtotal, member) + " 分");

        // new String 只用于制造“同内容、不同引用”。JS 字符串用 === 比值，Java 的 == 在这里比较引用。
        String fromRequest = new String("VIP");
        System.out.println("同一引用 " + (fromRequest == "VIP") + "，内容相同 " + isMember(fromRequest));

        // 03. 同一笔消费，改变一个条件作为对照。
        System.out.println("非会员应付 " + total(subtotal, false) + " 分");
    }

    // 前提是数量非负、容量为正。避免用 count + size - 1 造成整数溢出。
    static int boxes(int count, int size) {
        // Java 的 int 除法向零截断，14 / 6 得 2。
        // Math.ceil 此时收到的是 2.0，无法追回丢掉的小数。JS 的 number 除法会保留小数。
        // 本例按整箱数和余数决定是否补一箱，恰好装满 12 本不补箱。
        int full = count / size;
        int extra = count % size == 0 ? 0 : 1;
        return full + extra;
    }

    static long total(int cents, boolean member) {
        // 在此处让非会员订单恰好满 10000 分。若把 && 改为 ||，只要满额就会免掉本应支付的 600 分。
        boolean freeShipping = member && cents >= 10_000;
        int shipping = freeShipping ? 0 : 600;
        return (long) cents + shipping;
    }

    // 比较也要先看类型。两个 int 用 == 比数值，两个 String 用 == 比是否引用同一个对象。
    // 字符串字面量可能复用同一实例，所以只用字面量测试容易漏错。
    // 把来自请求的文本换成内容一样的新对象，就会出现 == 为假而 equals 为真。
    // 由确定非空的字面量调用 equals，缺失的等级自然返回 false。
    static boolean isMember(String tier) {
        return "VIP".equals(tier);
    }

    // 自测　把 isMember 的实现改为 tier == "VIP"。字面量可能通过，new String("VIP") 会暴露问题。
}
