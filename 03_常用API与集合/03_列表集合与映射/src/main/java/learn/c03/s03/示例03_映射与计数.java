package learn.c03.s03;

import java.util.List;

import static learn.c03.s03.清单统计.count;
import static learn.c03.s03.清单统计.distinct;

// 03.03 / 03　根目录执行 sh 脚本/运行.sh 03 03 03。
public class 示例03_映射与计数 {
    public static void main(String[] args) {
        // count 和 distinct 来自同包的清单统计.java，上面的静态导入允许省略类名。
        // subList(0, end) 包含下标 0，排除 end，所以 end=3 时能看到茶第二次出现。
        List<String> items = List.of("茶", "水", "茶", "奶");
        // 这里为了画出每一帧才反复统计前缀。4 次共读了 1+2+3+4 项，规模为 n 时约 n²/2。
        // 生产代码只对完整输入调用一次 count。
        for (int end = 1; end <= items.size(); end++) {
            System.out.println("03 前" + end + "项 " + count(items.subList(0, end)));
        }
        System.out.println("03 首次顺序=" + distinct(items));
        System.out.println("03 未购咖啡=" + count(items).getOrDefault("咖啡", 0));
    }
}
