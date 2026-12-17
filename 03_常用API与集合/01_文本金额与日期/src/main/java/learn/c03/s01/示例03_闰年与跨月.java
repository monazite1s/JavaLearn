package learn.c03.s01;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import static learn.c03.s01.订单清洗.*;

// 03.01 / 03　根目录执行 sh 脚本/运行.sh 03 01 03。
// 本节的共用定义在 订单清洗.java。按住 Ctrl 或 ⌘ 点击用到的类型可以查看实现。
public class 示例03_闰年与跨月 {
    public static void main(String[] args) {
        // LocalDate.parse 读取形如 2024-02-28 的日期。
        // plusDays 根据年份处理闰日，最后用格式化器换一种写法。
        // 比较三个次日结果，确认日期对象自己没有被改写。
        // 03 用固定输入复现实验，跨月时不必手算当月天数。
        for (String day : new String[]{"2024-02-28", "2025-02-28", "2025-12-31"}) {
            LocalDate order = LocalDate.parse(day);
            LocalDate due = arrival(order, 1);
            System.out.println("03 " + order + " -> " + due.format(DateTimeFormatter.ofPattern("uuuu/MM/dd")));
        }
    }
}
