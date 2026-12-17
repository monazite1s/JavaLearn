package learn.c03.s00;
import static learn.c03.s00.异常恢复.*;

// 03.00 / 02　根目录执行 sh 脚本/运行.sh 03 00 02。
// 本节的共用定义在 异常恢复.java。按住 Ctrl 或 ⌘ 点击用到的类型可以查看实现。
public class 示例02_捕获并保留根因 {
    public static void main(String[] args) {
        // parseQuantity 先去除首尾空白，再进行转换。
        // catch 收到原始异常后，把行号写进新消息，把原始异常作为 cause 交给父类构造方法。
        // 上层既可以给用户显示行号，也可以通过 getCause 查看技术原因。
        // 负数校验发生在解析以后，它没有底层转换错误。
        // 02 既要说明哪一行出错，又不能丢失底层转换异常。
        try {
            parseQuantity("茶", 3);
        } catch (ImportFailure error) {
            System.out.println("02 " + error.getMessage());
            System.out.println("根因 " + error.getCause().getClass().getSimpleName());
        } finally {
            System.out.println("02 本次读取结束");
        }
    }
}
