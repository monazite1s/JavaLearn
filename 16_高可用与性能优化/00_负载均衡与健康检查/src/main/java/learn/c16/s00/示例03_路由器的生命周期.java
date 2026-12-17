package learn.c16.s00;

import java.util.List;
import java.util.LinkedHashMap;
import static learn.c16.s00.健康轮询.*;

// 16.00 / 03　根目录执行 sh 脚本/运行.sh 16 00 03。
// 本节的共用定义在 健康轮询.java。按住 Ctrl 或 ⌘ 点击用到的类型可以查看实现。
public class 示例03_路由器的生命周期 {
    public static void main(String[] args) throws Exception {
        // 三个节点都在线，每次请求新建 Router 会丢掉上一轮位置，九次全部命中 A。
        // 共享一个实例后才能轮流命中。
        // synchronized 保护同一实例的选择过程，不会把多个 JVM 的进度合并到一起。
        var nodes = List.of(new Node("A", true), new Node("B", true), new Node("C", true));
        for (boolean reuse : new boolean[]{false, true}) {
            var counts = new LinkedHashMap<String, Integer>();
            Router shared = new Router();
            for (int i = 0; i < 9; i++) {
                // 对照组每次重建，所有请求都从零开始。
                Router router = reuse ? shared : new Router();
                String selected = router.next(nodes).orElseThrow();
                counts.merge(selected, 1, Integer::sum);
            }
            System.out.println("03 共用路由器=" + reuse + " 分布=" + counts);
        }
    }
}
