package learn.c15.s00;

import java.util.OptionalInt;

// 15.00　断开通信时，副本返回 0、旧值与暂时无法回答各代表什么？
// 在项目根目录运行 sh 脚本/运行.sh 15 00。对应断言在 分区与一致性测试.java。

// 失联时，查不到最新库存等于卖完了吗？
// 把两个副本画成 A、B。起初数量和版本都是 10、0。
// 切断传递后，A 完成一次更新，B 的本地数据却和“什么也没发生”完全相同。
// 仅凭 B 能看到的输入，它无法分辨外面有没有一次已完成的写入，这才是这里的取舍来源。
//
// 若要求线性一致的最新读取，无法确认时本例返回 OptionalInt.empty，表示这次读失败。
// OptionalInt.of(0) 则是有答案且库存为零。
// 若选择让页面仍能展示旧数据，可以返回本地副本，但确认购买时不能再把这个数字当作最新承诺。

public class 分区与一致性 {
    enum ReadPolicy { REQUIRE_FRESH, ALLOW_STALE }
    record Stock(int quantity, long version) {}

    static class Replicas {
        private Stock primary = new Stock(10, 0);
        private Stock follower = primary;

        Stock write(int quantity) {
            primary = new Stock(quantity, primary.version() + 1);
            return primary;
        }

        // 恢复连通后，单写者为每次写入递增版本，接收方只接受更新的版本。
        // 先到版本 2，再到版本 1，就不会被旧事件覆盖。
        // 最终一致还需要更新能继续送达，且系统在没有新写入时能收敛。多个写者独立编号不能直接套用这个模型。
        void deliver(Stock update) {
            // 消息可能重复或乱序到达。只比较版本，不按库存数值大小判断新旧。
            if (update.version() > follower.version()) follower = update;
        }

        // 跟着 readB 看三个分支。能连接时，先把最新快照交给 deliver，再返回副本里的值。
        // 断开且要求最新时，返回空的 OptionalInt，表示没有办法满足这次读取要求。
        // 断开且允许旧值时，直接返回手上保留的数字。
        // 不要为了少写一次分支就把空结果换成零，零件库存是明确的业务事实，无法确认则意味着需要等待或重新查询。
        OptionalInt readB(ReadPolicy policy, boolean connected) {
            // BASE 中的最终一致性也需要实现追平机制。假定不再写入，通信恢复，且缺失更新确实送达，副本才会收敛。
            // 这里用单个写入者分配版本，deliver 只接受更新的快照。若消息乱序，旧版本无法覆盖新版本。
            // 这个条件无法直接解决多个节点同时写入造成的冲突。
            // 能够联络主节点时，在读取前追平副本。
            if (connected) deliver(primary);
            else if (policy == ReadPolicy.REQUIRE_FRESH) return OptionalInt.empty();
            return OptionalInt.of(follower.quantity());
        }
    }

    // 假设没有其他写入，A 的写操作在读取开始前已经完成。此时若要求线性一致，成功读取应反映刚才那次写入。
    // 分区期间 B 无法区分「A 仍是十件」和「A 已卖掉一件」两种情况。
    // 坚持给出成功答复就可能读旧值，坚持返回可确认的值就可能无法成功响应。CAP 的冲突发生在这个特定条件下。
    public static void main(String[] args) {
        var pair = new Replicas();
        var change = pair.write(9);
        System.out.println("实验 主节点已提交=" + change);
        System.out.println("实验 断开，要求最新=" + pair.readB(ReadPolicy.REQUIRE_FRESH, false));
        System.out.println("实验 断开，允许旧值=" + pair.readB(ReadPolicy.ALLOW_STALE, false));
        System.out.println("实验 恢复后读=" + pair.readB(ReadPolicy.REQUIRE_FRESH, true));
        // 再次断开时，副本保留上一次追平的数据。
        System.out.println("实验 再次断开=" + pair.readB(ReadPolicy.ALLOW_STALE, false));
    }

    // 自测　先把库存写成七，再写成十二，最后才投递第一条消息。副本成功追到十二后，不应退回七。
}
