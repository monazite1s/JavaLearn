package learn.c03.s01;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import static learn.c03.s01.订单清洗.*;

// 03.01 / 01　根目录执行 sh 脚本/运行.sh 03 01 01。
// 本节的共用定义在 订单清洗.java。按住 Ctrl 或 ⌘ 点击用到的类型可以查看实现。
public class 示例01_清洗文本 {
    public static void main(String[] args) {
        // 输出中的方括号用来显示空格所在的位置。strip 删除两端空白，保留内部空格。
        // Locale.ROOT 让标签的大小写转换不依赖运行机器的默认地区。比对清洗后的内容要用 equals。
        // 01 清洗用于比对的标签，保留原始录入文本。
        String raw = "  Java SE  ";
        String cleaned = normalize(raw);
        System.out.println("01 原文=[" + raw + "] 结果=[" + cleaned + "]");
        System.out.println("01 忽略两端空白后相等 " + cleaned.equals(normalize("JAVA SE")));
        System.out.println("01 保留内部空格 [" + normalize(" A  B ") + "]");
    }
}
