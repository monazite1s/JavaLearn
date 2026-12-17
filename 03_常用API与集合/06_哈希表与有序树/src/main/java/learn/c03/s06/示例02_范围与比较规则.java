package learn.c03.s06;

import java.util.Comparator;
import java.util.List;
import java.util.TreeMap;

// 03.06 / 02　sh 脚本/运行.sh 03 06 02
// 二叉搜索树在每个节点做一次比较。目标更小往左，更大往右，等于零则命中。
// 假想从 11 出发查 19。11 太小，记为备选。遇 21 太大，向左走到 17，
// 17 比 11 更接近目标，更新备选。若再无右孩子，答案就是 17。
// TreeMap 用红黑树限制高度。旋转可能改变根，下面只依赖有序结果，不假设实际根是 11。
public class 示例02_范围与比较规则 {
    static TreeMap<Integer, String> versions() {
        var tree = new TreeMap<Integer, String>();
        for (int v : List.of(11, 8, 21, 17)) tree.put(v, "v" + v);
        return tree;
    }

    public static void main(String[] args) {
        var tree = versions();
        // floor 允许正好等于目标，lower 严格小于。19 不在树中，两者都选 17。
        // 改问 17 才能看出区别，floor 选 17，lower 只能选 11。
        System.out.println("向下取整与严格更小 " + tree.floorKey(17) + " / " + tree.lowerKey(17));
        var range = tree.subMap(11, true, 21, false); // 左闭右开，视图与原树共用映射
        System.out.println("范围 " + range.keySet());
        range.remove(11);
        System.out.println("从视图删除后 " + tree.keySet());

        // 比较器既规定顺序，又参与判定键。只按长度比，app 和 web 会被当成同一个键。
        // 这是故意展示的错误设计。若不同名字都应保留，在长度相同后继续比较文本。
        Comparator<String> byLength = Comparator.comparingInt(String::length);
        var lossy = new TreeMap<String, Integer>(byLength);
        var complete = new TreeMap<String, Integer>(byLength.thenComparing(Comparator.naturalOrder()));
        for (String key : List.of("app", "web")) {
            lossy.put(key, key.charAt(0) - 'a');
            complete.put(key, key.charAt(0) - 'a');
        }
        System.out.println("仅按长度 " + lossy.size() + "，加上文本 " + complete.size());
    }
}
