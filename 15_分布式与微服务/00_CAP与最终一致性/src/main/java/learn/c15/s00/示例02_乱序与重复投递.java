package learn.c15.s00;


// 15.00 / 02　根目录执行 sh 脚本/运行.sh 15 00 02。
// 对照主例 分区与一致性.java，这次只看“乱序与重复投递”。
public class 示例02_乱序与重复投递 {
    public static void main(String[] args) throws Exception {
        // 消息到达不等于副本接受。版本 2 的库存 15 已经生效，再来同版本就重复，再来版本 1 就过时。
        // 两种消息都应保留现状。若写成无条件赋值，最晚到达的旧消息会把副本向过去拉回。

        // 先投递版本 2，再重复投递它，最后送达更旧的版本。
        // deliver 只接受更新的快照，因此副本不会退回到先前的库存。
        // 先补货、后扣减，故意把较大的旧库存最后送到副本。
        var pair = new 分区与一致性.Replicas();
        var earlier = pair.write(20);
        var later = pair.write(15);
        for (var message : new 分区与一致性.Stock[]{later, later, earlier}) {
            pair.deliver(message);
            // 禁用自动追平，只看当前副本。
            int current = pair.readB(分区与一致性.ReadPolicy.ALLOW_STALE, false).getAsInt();
            System.out.printf("收到版本=%d，消息库存=%d，副本库存=%d%n",
                message.version(), message.quantity(), current);
        }
    }
}
