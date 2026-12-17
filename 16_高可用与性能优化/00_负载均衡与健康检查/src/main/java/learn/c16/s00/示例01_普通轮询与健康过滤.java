package learn.c16.s00;

import java.util.List;
import static learn.c16.s00.健康轮询.*;

// 16.00 / 01　根目录执行 sh 脚本/运行.sh 16 00 01。
// 本节的共用定义在 健康轮询.java。按住 Ctrl 或 ⌘ 点击用到的类型可以查看实现。
public class 示例01_普通轮询与健康过滤 {
    public static void main(String[] args) throws Exception {
        // 在 next 的取余语句打断点。第一次从 0 选 A，下一次从 1 开始，检查 B 后继续走到 C。
        // 读完下标 2 的节点后游标暂时为 3，下一次取余才回到 0。
        // 对照直接轮询一列，看看本来会有几次请求发给离线节点。
        var nodes = List.of(new Node("A", true), new Node("B", false), new Node("C", true));
        Router router = new Router();
        for (int i = 0; i < 6; i++) {
            Node naive = nodes.get(i % nodes.size());
            String selected = router.next(nodes).orElseThrow();
            System.out.println("01 请求=" + (i + 1) + " 直接轮询=" + naive.id()
                    + " 健康过滤=" + selected + " 下一游标=" + router.cursor());
        }
    }
}
