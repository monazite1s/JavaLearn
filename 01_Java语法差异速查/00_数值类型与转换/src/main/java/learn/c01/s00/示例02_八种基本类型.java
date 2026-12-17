package learn.c01.s00;

/** 什么样的数据需要 long，什么样的数据适合 boolean？ */
public class 示例02_八种基本类型 {
    public static void main(String[] args) {
        // 大整数写 L 很关键。没有后缀的十进制整数字面量如果超过允许范围，编译器在赋给 long
        // 之前就已经无法接受它。用 long 接收并不会自动修复字面量。

        // 八个基本类型里只有 boolean 不参与数值运算。
        // 下面的下划线只是源码分组符号，L 和 F 决定字面量本身的类型。

        // 四种有符号整数，占用的位数依次为 8、16、32、64。
        byte shelf = 12;
        short pages = 480;
        int copies = 100_000;
        long isbn = 9_787_302_000_001L;
        System.out.println(shelf + " 号架 " + pages + " 页，印数 " + copies + "，编号 " + isbn);

        // 两种浮点类型常用于近似测量。
        float width = 18.5F;
        double weight = 0.75;
        System.out.println(width + " 厘米，" + weight + " 千克");

        char area = 'A';
        boolean available = copies > 0;
        System.out.println(area + " 区可售 " + available);
    }
}
