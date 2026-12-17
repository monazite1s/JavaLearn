package learn.c16.s00;

import java.util.List;
import static learn.c16.s00.健康轮询.*;

// 16.00 / 02　根目录执行 sh 脚本/运行.sh 16 00 02。
// 本节的共用定义在 健康轮询.java。按住 Ctrl 或 ⌘ 点击用到的类型可以查看实现。
public class 示例02_全部离线与恢复 {
    public static void main(String[] args) throws Exception {
        // 节点全离线时先检查循环是否有上限，再看空结果如何被调用者处理。
        // 返回任意一个离线地址只会把失败推迟到下一层。

        // 循环最多检查当前列表长度次。列表为空时不会进入循环，因此没有除以零的问题。全部离线时扫描一圈就交还决定权。
        // 恢复或缩容只需传入新的快照，旧游标通过取余重新落在合法范围。
        Router router = new Router();
        var down = List.of(new Node("A", false), new Node("B", false));
        var recovered = List.of(new Node("A", false), new Node("B", true));
        System.out.println("02 空列表=" + router.next(List.of()).orElse("降级"));
        System.out.println("02 全部离线=" + router.next(down).orElse("降级"));
        // 使用同一个路由器，下一次传入新的健康快照。
        System.out.println("02 恢复一台=" + router.next(recovered).orElse("降级"));
        System.out.println("02 缩容后=" + router.next(List.of(new Node("C", true))).orElse("降级"));
    }
}
