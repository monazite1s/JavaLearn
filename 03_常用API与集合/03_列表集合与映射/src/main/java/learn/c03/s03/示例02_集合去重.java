package learn.c03.s03;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

// 03.03 / 02　根目录执行 sh 脚本/运行.sh 03 03 02。
public class 示例02_集合去重 {
    public static void main(String[] args) {
        // 先猜第二次出现的茶会不会挪到水后面。LinkedHashSet 保存首次插入顺序，重复添加不会重新排队。
        // 清单统计中的 distinct 用同一性质去重，再把结果转回不可修改的列表。
        Set<String> seen = new LinkedHashSet<>();
        for (String item : List.of("茶", "水", "茶", "奶")) {
            // 把 add 的返回值当作“集合结构真的变了吗”。
            // 第一次遇到茶时保存它并返回 true，第三项再次遇到茶只返回 false。
            // 若先 contains 再 add，就在两次操作里重复判断了同一个问题。
            boolean first = seen.add(item);
            System.out.println("02 " + item + " 首次=" + first + " 当前=" + seen);
        }
    }
}
