package learn.c03.s06;

import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;

// 03.06　sh 脚本/运行.sh 03 06
// 接到一份版本清单。精确匹配与“找不超过当前版本的最高版本”需要的索引不同。
// 这里的索引指为了便于查询而维护的组织方式。HashMap 按哈希分散键，TreeMap 按比较结果组织键。
// Map<K,V> 只约定从键 K 到值 V 的映射，遍历顺序和额外的范围查询能力由具体实现决定。
public class 键的身份 {
    public static void main(String[] args) {
        // 给定清单 8、11、17、21，目标是选不超过 19 的最大键。只讨论数字大小。
        // 问题一，有没有 19？HashMap.get 先借助哈希缩小搜索范围，
        // 再核对键。查不到 19 只说明这个键缺席，它没有告诉我们 17 在哪里。
        // 若只查一次，直接扫一遍也行。每遇到一个不大于 19 且比之前更大的键，
        // 就换掉手中的候选。这个做法最多要检查全部 n 个键。
        Map<Integer, String> versions = new HashMap<>();
        versions.put(21, "v21");
        versions.put(8, "v8");
        versions.put(17, "v17");
        versions.put(11, "v11");
        System.out.println("精确匹配 19 " + versions.get(19)); // 本例不存 null，查不到才是 null
        // 把映射复制到按键排序的树要付出建树成本。若总有范围查询，应直接维护有序索引。
        var sorted = new TreeMap<>(versions);
        // 问题二，反复找下界候选时，有序索引怎样省下扫描？
        // 假设当前节点是 11，目标 19 更大，记住 11，左子树整片都可跳过。
        // 若下个节点是 21，它和右子树全部太大，再向左找。碰到 17 就更新候选。
        // 这里演示剪掉搜索范围的原因，具体的根节点由树的平衡过程决定。
        // TreeMap 维护红黑树，把树高限制在对数量级，查找沿一条路径前进。
        // 若把 sorted 声明成 Map<Integer, String>，编译器只允许调用 Map 声明的方法。
        // 要用 floorKey，可以声明为 NavigableMap<Integer, String>，或像这里让 var 推断 TreeMap。
        System.out.println("可用版本 " + sorted.floorKey(19));
        // 预测边界。改为 7，没有更小或相等的键，返回 null。改为 17，会命中 17 本身。
        // 示例 01 检验“同一个键”怎样判断，示例 02 再看比较器对键身份的影响。
        示例01_碰撞与覆盖.main(args);
        示例02_范围与比较规则.main(args);
    }
}
