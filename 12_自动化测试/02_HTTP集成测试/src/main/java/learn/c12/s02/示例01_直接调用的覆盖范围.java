package learn.c12.s02;


// 12.02 / 01　根目录执行 sh 脚本/运行.sh 12 02 01。
// 对照主例 接口联调.java，这次只看“直接调用的覆盖范围”。
public class 示例01_直接调用的覆盖范围 {
    public static void main(String[] args) throws Exception {
        // 调用时传进的是已经构造好的 int，因而这条路径天然绕过了查询字符串到整数的转换。

        // 2L 让乘法直接在 long 范围内执行。
        // 若写成两个 int 相乘再把结果赋给 long，就可能在赋值前已经溢出。
        // 只测整数运算，观察结果怎样突破 int 的上限。
        var controller = new 接口联调();
        for (int n : new int[]{4, -3, Integer.MAX_VALUE}) {
            int narrow = 2 * n;
            long actual = controller.doubleValue(n).result();
            System.out.printf("输入=%d，int 乘法=%d，接口运算=%d%n", n, narrow, actual);
        }
    }
}
