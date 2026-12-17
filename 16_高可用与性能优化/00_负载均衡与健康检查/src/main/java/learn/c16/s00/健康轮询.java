package learn.c16.s00;

import java.util.List;
import java.util.Optional;

// 16.00　上次轮询停在第 3 个位置，下一次只剩 1 个节点，游标如何继续？
// 在项目根目录运行 sh 脚本/运行.sh 16 00。对应断言在 健康轮询测试.java。

// 节点明明有三台，为什么只在两台之间切换？
// 健康检查和负载均衡回答不同问题。前者提供目前哪些节点可用的快照，后者从这些候选里选择这次交给谁。
// 这里的 Node 已经带着 healthy 标记，路由器并没有真的发探测请求。
// 真实部署中，快照和下一次网络调用之间仍可能发生故障。
//
// synchronized 让同一路由器上的游标更新互斥，不能保证多台网关共享进度。
// 普通轮询还假设请求代价和实例能力相近。遇到慢节点时，即使分到相同请求数，积压量也可能完全不同，
// 可以进一步比较按权重或活跃请求数选择的方案。

// 普通轮询每次向后移动一格，到队尾后从头开始。它在所有节点都健康且处理能力接近时很直观。
// 加入健康状态后，游标要记录下一次从哪里开始查找，遇到离线节点就继续向后，不能把请求直接交给它。
public class 健康轮询 {
    record Node(String id, boolean healthy) {}

    // 把 while 循环写成“找到健康节点才返回”，会在全部故障时永远不退出。
    // 健康状态也可能在选中之后改变，真实调用仍需设置超时与失败处理。
    // 节点顺序每次重排时，不能仅靠下标保证长期公平。
    static class Router {
        private int cursor;

        int cursor() {
            return cursor;
        }

        // cursor 保存下一次开始检查的位置。A、B、C 中 B 不可用，第一次选 A，第二次从 B
        // 开始跳过它再选 C，第三次回绕到 A。每次最多检查节点总数次，全都离线就返回空。
        // 若在每次请求里重新 new Router，游标总从第一个节点开始。
        synchronized Optional<String> next(List<Node> nodes) {
            // 每个位置只检查一次，避免全部离线时陷入循环。
            for (int i = 0; i < nodes.size(); i++) {
                cursor %= nodes.size();
                Node node = nodes.get(cursor++);
                if (node.healthy()) return Optional.of(node.id());
            }
            return Optional.empty();
        }
    }

    // Router.next 返回 Optional<String>。
    // 选到节点时携带名字，没有可用节点时返回 empty。
    // 调用方据此决定返回旧值、提示暂时不可用，或在业务允许时将任务放入队列。
    // 路由器不主动发网络探测，所有判断依赖输入快照。
    static List<String> demo() {
        var nodes = List.of(new Node("A", true), new Node("B", false), new Node("C", true));
        var router = new Router();
        return List.of(router.next(nodes).orElseThrow(), router.next(nodes).orElseThrow(),
                router.next(nodes).orElseThrow());
    }

    public static void main(String[] args) throws Exception {
        示例01_普通轮询与健康过滤.main(args);
        示例02_全部离线与恢复.main(args);
        示例03_路由器的生命周期.main(args);
    }

    // 自测　让 B 在第四个请求前恢复，其余条件不变。
    // 先写出前六次健康选择，再运行核对，应得到 A、C、A、B、C、A。
}
