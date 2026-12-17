package learn.c12.s00;


// 12.00 / 02　根目录执行 sh 脚本/运行.sh 12 00 02。
// 对照主例 边界断言.java，这次只看“整数溢出反例”。
public class 示例02_整数溢出反例 {
    public static void main(String[] args) throws Exception {
        // 用 long 算一份独立的期望值来对照 int 版本。
        // 若把溢出公式再抄到断言里，两个错误值会彼此相等，测试反而变绿。

        // 2147483647 加 1 已经越过 int 上限。如果相加后才转 long，负值已产生。
        // 对照组在第一次加法前就扩大类型。
        // 用长整数作为对照，观察先加再除在最大值处的错误。
        int size = 2;
        for (int count : new int[]{20, Integer.MAX_VALUE - 1, Integer.MAX_VALUE}) {
            int unsafe = (count + (size - 1)) / size;
            long expected = ((long) count + size - 1) / size;
            int actual = 边界断言.pages(count, size);
            System.out.printf("输入=%d，先加再除=%d，长整数对照=%d，实际=%d%n",
                count, unsafe, expected, actual);
        }
    }
}
