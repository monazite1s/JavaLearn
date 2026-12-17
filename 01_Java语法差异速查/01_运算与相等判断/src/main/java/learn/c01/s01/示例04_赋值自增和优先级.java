package learn.c01.s01;

/** ++ 在变量前后时，取到的是哪个值？ */
public class 示例04_赋值自增和优先级 {
    public static void main(String[] args) {
        // 让每个变量都从 3 开始。执行完自增变量都存了 4，区别在于赋给别人的值是 3 还是 4。
        // 单独执行自增时通常看不出区别，把表达式的值交给另一个变量才有对照。

        int a = 3;
        int previous = a++;
        System.out.println("后置返回 " + previous + "，现在 " + a);
        int b = 3;
        int current = ++b;
        System.out.println("前置返回 " + current + "，现在 " + b);
        // amount += 3 * 10 先算 3 × 10，再把 30 加到原来的 100，写回 130。
        // 对照最后一行，括号要求先算 100 + 3，再乘 10，结果变成 1030。
        int amount = 100;
        amount += 3 * 10;
        System.out.println(amount);      // 130
        System.out.println((100 + 3) * 10); // 1030
    }
}
