package learn.c03.s00;
import static learn.c03.s00.异常恢复.*;

// 03.00 / 03　根目录执行 sh 脚本/运行.sh 03 00 03。
// 本节的共用定义在 异常恢复.java。按住 Ctrl 或 ⌘ 点击用到的类型可以查看实现。
public class 示例03_逐行恢复 {
    public static void main(String[] args) {
        // 把断点放在 sum += 所在行。转换失败时，加法和赋值都没有完成。catch 处理这一行，然后循环继续。
        // 如果把 try 放在整个循环外，第一次异常就会跳出循环，后面两笔合法记录也会被漏掉。
        // 03 把 try 放在循环内部，单行失败不影响后续行。
        String[] rows = {" 3 ", "x", "-2", "0", "5"};
        int sum = 0;
        for (int i = 0; i < rows.length; i++) {
            try {
                sum += parseQuantity(rows[i], i + 1);
                System.out.println("03 行" + (i + 1) + " 累计=" + sum);
            } catch (ImportFailure error) {
                System.out.println("03 跳过 " + error.getMessage());
            }
        }
    }
}
