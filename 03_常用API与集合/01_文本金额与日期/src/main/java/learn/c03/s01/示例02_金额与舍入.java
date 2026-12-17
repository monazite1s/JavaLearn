package learn.c03.s01;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import static learn.c03.s01.订单清洗.*;

// 03.01 / 02　根目录执行 sh 脚本/运行.sh 03 01 02。
// 本节的共用定义在 订单清洗.java。按住 Ctrl 或 ⌘ 点击用到的类型可以查看实现。
public class 示例02_金额与舍入 {
    public static void main(String[] args) {
        // double 不能精确表示所有十进制小数，先看 0.1 + 0.2 的结果。
        // 再用带引号的十进制文本构造 BigDecimal。
        // 单价 3.335 乘 3 得 10.005，最后保留两位为 10.01。
        // 若先把单价变成 3.34，就会得到 10.02。
        // 02 比较二进制浮点数与从十进制文本创建的金额。
        System.out.println("02 double " + (0.1 + 0.2));
        // add 生成新的十进制结果。直接写 new BigDecimal(0.1)
        // 会精确保留传进来的浮点近似值，那时已丢掉原始十进制文本。
        BigDecimal sum = new BigDecimal("0.1").add(new BigDecimal("0.2"));
        System.out.println("02 decimal " + sum);
        for (String price : new String[]{"0.10", "3.335", "1.999"}) {
            System.out.println("02 " + price + " × 3 = " + total(price, 3));
        }
    }
}
