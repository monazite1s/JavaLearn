package learn.c01.s02;

/** 循环变量和累加器为什么放在不同的位置？ */
public class 示例03_for循环与累加 {
    public static void main(String[] args) {
        // 循环体里的 i 只表示眼前这一项。sum 要跨轮保留，才能让前一次的 3 和本次的 3 得到 6。
        // 若把初始化放进循环，看到的会是 1、2、3、4、5，最后一轮也只有 5。

        // 把 sum 写到循环内部，每轮就会重新归零。
        int sum = 0;
        for (int i = 1; i <= 5; i++) {
            sum += i;
            System.out.println("刚加上 " + i + "，当前总和 " + sum);
        }
        System.out.println("总和 " + sum);

        // 对照实验。步长改变以后，进入循环体的次数也会改变。
        for (int i = 5; i > 0; i -= 2) {
            System.out.println("倒着走 " + i);
        }
    }
}
