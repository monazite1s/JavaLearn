package learn.c15.s01;

import org.apache.zookeeper.data.Stat;
import java.nio.charset.StandardCharsets;

// 15.01 / 02　根目录执行 sh 脚本/运行.sh 15 01 02。
// 对照主例 服务注册与发现.java，这次只看“版本冲突后重新读取”。
public class 示例02_版本冲突后重新读取 {
    public static void main(String[] args) throws Exception {
        // 先用已过期的版本提交会失败。
        // 重新获取当前值与版本，再基于 green 更新为 green-reviewed，版本从 1 增加到 2。
        // 观察旧版本被拒绝，再依据新读出的内容决定是否写入。
        服务注册与发现.withClient(client -> {
            var conflict = 服务注册与发现.update(client);
            System.out.println("旧写入被拒绝=" + conflict.staleRejected());
            var stat = new Stat();
            String value = new String(client.getData().storingStatIn(stat).forPath("/settings"),
                StandardCharsets.UTF_8);
            // 只在当前颜色是 green 时追加标记，避免无条件覆盖。
            if (value.equals("green")) {
                var changed = client.setData().withVersion(stat.getVersion())
                    .forPath("/settings", (value + "-reviewed").getBytes(StandardCharsets.UTF_8));
                System.out.println("提交后的版本=" + changed.getVersion());
                System.out.println(new String(client.getData().forPath("/settings"), StandardCharsets.UTF_8));
            }
            return null;
        });
    }
}
