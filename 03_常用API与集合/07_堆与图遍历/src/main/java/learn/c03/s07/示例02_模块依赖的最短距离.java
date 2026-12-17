package learn.c03.s07;

import java.util.ArrayDeque;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// 03.07 / 02　sh 脚本/运行.sh 03 07 02
// 图由顶点和边构成。用模块名当顶点，A 引入 B 就画一条 A → B 的有向边。
// 邻接表把每个模块直接引用的模块放进 List。多个父节点可共享同一依赖，还可能有环。
// 问题是“最少沿几次 import 能碰到它”，无须得到合法的编译顺序。
public class 示例02_模块依赖的最短距离 {
    static Map<String, Integer> distances(Map<String, List<String>> edges, String start) {
        var distance = new LinkedHashMap<String, Integer>(); // 已发现的节点和最少跳数
        var pending = new ArrayDeque<String>();              // 已发现但尚未检查其出边
        distance.put(start, 0);
        pending.addLast(start);

        while (!pending.isEmpty()) {
            String current = pending.removeFirst();
            // 队头的所有同层节点都排在新发现的下一层之前。每条边代价都是一跳，
            // 所以下一层节点第一次被发现时，就已经没有更短的路径在后面等着了。
            for (String next : edges.getOrDefault(current, List.of())) {
                if (distance.containsKey(next)) continue;
                // 入队时就登记。若等取出才判重，“路由”和“主题”都可能把“公共”塞入队列。
                distance.put(next, distance.get(current) + 1);
                pending.addLast(next);
            }
        }
        return distance;
    }

    public static void main(String[] args) {
        var graph = Map.of("入口", List.of("路由", "主题"),
                           "路由", List.of("公共"),
                           "主题", List.of("公共"),
                           "公共", List.of("入口"));
        // 待处理队列依次为 [入口] → [路由,主题] → [主题,公共] → [公共] → []。
        // 遇到环时入口早已登记，直接跳过。删掉判重后则会不断绕圈，切勿无界运行。
        // 这个最短距离按边数计算。若入口直达公共需要 100 毫秒，经路由两段各需 5 毫秒，BFS 仍选一跳。
        // 想要最少时间要按累计耗时重新比较候选路径。
        System.out.println("最少跳数 " + distances(graph, "入口"));
    }
}
