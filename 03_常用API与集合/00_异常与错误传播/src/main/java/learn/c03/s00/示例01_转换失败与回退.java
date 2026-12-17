package learn.c03.s00;
import static learn.c03.s00.异常恢复.*;

// 03.00 / 01　根目录执行 sh 脚本/运行.sh 03 00 01。
// 本节的共用定义在 异常恢复.java。按住 Ctrl 或 ⌘ 点击用到的类型可以查看实现。
public class 示例01_转换失败与回退 {
    public static void main(String[] args) {
        // 关注第一个和第三个输入。文本 10 本来就能转换，x 转换失败，两者却得到相同的结果。
        // 如果使用者需要知道哪些行出错，仅返回默认值就会丢失信息。最后的纯数字也会失败，因为超出 int 范围。
        // 01 同样返回 10，来源却可能是有效输入或回退值。
        for (String text : new String[]{"10", "0", "x", "2147483648"}) {
            System.out.println("01 " + text + " -> " + parse(text, 10));
        }
    }
}
