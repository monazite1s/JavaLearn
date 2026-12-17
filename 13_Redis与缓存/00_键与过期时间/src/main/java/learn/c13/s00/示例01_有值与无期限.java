package learn.c13.s00;

import io.lettuce.core.SetArgs;
import static learn.c13.s00.键的生命周期.*;

// 13.00 / 01　根目录执行 sh 脚本/运行.sh 13 00 01。
// 本节的共用定义在 键的生命周期.java。按住 Ctrl 或 ⌘ 点击用到的类型可以查看实现。
public class 示例01_有值与无期限 {
    public static void main(String[] args) throws Exception {
        // 先预测一个没有写过的键会得到什么。第一次 SET 使 TTL 从 -2 变为 -1。
        // 再用 EX 选项写入带期限的新标题。最后一次普通 SET 看似只是修改标题，实际把有效期一并清掉。
        // 调试时可在每次写入后查看返回值。
        withRedis(commands -> {
            String key = "book:42:title";
            System.out.println("01 初始值=" + commands.get(key) + " TTL=" + commands.ttl(key));
            commands.set(key, "Java");
            System.out.println("01 普通写入=" + commands.get(key) + " TTL=" + commands.ttl(key));
            commands.set(key, "Java 17", SetArgs.Builder.ex(60));
            System.out.println("01 设置有效期=" + (commands.ttl(key) > 0));
            // 再次普通 SET 会移除原有期限，不能假设 TTL 自动保留。
            commands.set(key, "Java 进阶");
            System.out.println("01 覆盖后 TTL=" + commands.ttl(key));
            return null;
        });
    }
}
