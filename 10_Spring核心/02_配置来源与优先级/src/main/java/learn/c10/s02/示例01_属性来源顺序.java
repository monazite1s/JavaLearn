package learn.c10.s02;

import org.springframework.core.env.*;
import java.util.Map;

// 10.02 / 01　根目录执行 sh 脚本/运行.sh 10 02 01。
// 对照主例 配置读取.java，这次只看“属性来源顺序”。
public class 示例01_属性来源顺序 {
    public static void main(String[] args) throws Exception {
        // 两份来源用同一个正确的键记录不同数值，才看得出查找顺序。覆盖表在前读到 5，基础表在前读到 12。
        // 若第一份表中根本没有这个键，就会继续找下一份，别把“缺失”看成覆盖成空值。

        // addFirst 把属性源放在队首。读取时先找到的值生效。
        // 覆盖表在前得到 5，交换顺序后先命中基础表中的 12。
        // 交换两个属性来源的位置，观察同一个键如何取到不同值。
        var env = new StandardEnvironment();
        var sources = env.getPropertySources();
        String key = "lesson.page.size";
        sources.addFirst(new MapPropertySource("defaultPage", Map.of(key, "12")));
        sources.addFirst(new MapPropertySource("customPage", Map.of(key, "5")));
        System.out.println("覆盖表在前=" + env.getProperty(key, Integer.class));
        sources.addBefore("customPage", sources.get("defaultPage"));
        System.out.println("基础表在前=" + env.getProperty(key, Integer.class));
    }
}
