package learn.c15.s00;


// 15.00 / 01　根目录执行 sh 脚本/运行.sh 15 00 01。
// 对照主例 分区与一致性.java，这次只看“分区与零库存”。
public class 示例01_分区与零库存 {
    public static void main(String[] args) throws Exception {
        // 用 isPresent 区分没有可靠读数和明确的零值。
        // 若很早就 orElse(0)，调用方将再也没办法区分这两种失败处理。

        // 写入 0 后，断开连接且要求最新数据时，副本无法确认结果。
        // 恢复通信后才明确看到库存为 0，页面不能把这两种情况合并成售罄。
        // 对比无法确认库存与已确认售罄这两种状态。
        var pair = new 分区与一致性.Replicas();
        pair.write(0);
        for (boolean connected : new boolean[]{false, true}) {
            var result = pair.readB(分区与一致性.ReadPolicy.REQUIRE_FRESH, connected);
            String display = result.isEmpty() ? "请稍后查询" : "库存为 " + result.getAsInt();
            System.out.println("连接=" + connected + "，显示=" + display);
        }
    }
}
