package learn.c03.s01;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

// 03.01　单价 3.335，买三件，为什么先算总价再舍入会得到 10.01？
// 在项目根目录运行 sh 脚本/运行.sh 03 01。对应断言在 订单清洗测试.java。

// 哪一步决定多出的一分钱？
// 字符串、十进制金额和日期都能表示成一段文本，但做运算前需要恢复各自的含义。String 是不可变对象。
// strip 去掉两端空白，toLowerCase(Locale.ROOT) 按语言无关的约定转小写。
// 二者都返回结果，丢掉返回值时 raw 并不会变。人名显示等需要本地语言规则时应另选 Locale。

public class 订单清洗 {
    public static void main(String[] args) {
        // 想单独看某一步，可以直接运行对应示例的 main。
        示例01_清洗文本.main(args);
        示例02_金额与舍入.main(args);
        示例03_闰年与跨月.main(args);
    }

    // 先确定规则再选方法。本例标签不区分大小写并忽略两端空白，金额按整笔总价四舍五入到分，配送天数按自然日计算。
    // 换成区分大小写的商品编号、逐件舍入的发票或工作日配送时，这三个规则都可能需要修改。
    static String normalize(String tag) {
        return tag.strip().toLowerCase(Locale.ROOT);
    }

    // new BigDecimal(0.1) 走的是 double 构造方法，会带入二进制近似值。
    // 日期格式中大写 MM 表示月份，小写 mm 表示分钟。LocalDate 没有分钟字段。
    // 若忘记接收 plusDays 的返回值，再打印订单日期仍会得到原值。
    static BigDecimal total(String unitPrice, int quantity) {
        // BigDecimal 用一个整数和一个十进制小数位数表示数值。
        // 3.335 可以理解为 3335 × 10⁻³。若先经过二进制浮点数，构造器接到的可能已带误差。
        // 本例直接从文本构造，再乘 3 得 10.005，最后 HALF_UP 保留两位得 10.01。
        // 若约定逐件结算，先得到 3.34 再乘 3 会是 10.02。舍入点是接口需要写清的业务规则。
        BigDecimal price = new BigDecimal(unitPrice);
        if (quantity < 0 || price.signum() < 0) throw new IllegalArgumentException("金额或数量为负");
        // 在计算完总价之后统一保留两位。
        return price.multiply(BigDecimal.valueOf(quantity)).setScale(2, RoundingMode.HALF_UP);
    }

    // 日期也要选对表示。LocalDate 只是一页日历上的年月日，加一天能跨过闰年二月。
    // Instant 表示时间线上一个时刻。接口传来带 Z 的时间戳时，先约定用哪个时区解释它，
    // 才能得到当地的日期。把日期直接换成固定的毫秒数相加可能跨越夏令时切换。
    static LocalDate arrival(LocalDate order, int days) {
        if (days < 0) throw new IllegalArgumentException("天数为负");
        return order.plusDays(days);
    }

    // 自测　用单价 1.004 与 1.005 各买一件，预期 1.00 与 1.01。
    // 再以零件数量测试结果是否保留两位小数。
}
