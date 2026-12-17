package learn.c13.s00;

import io.lettuce.core.RedisClient;
import io.lettuce.core.RedisURI;
import io.lettuce.core.SetArgs;
import learn.common.临时缓存服务;

// 13.00　键消失后为什么 TTL 返回 -2，怎样和长期有效的键区分？
// 在项目根目录运行 sh 脚本/运行.sh 13 00。对应断言在 键的生命周期测试.java。

// 一个键从写入到消失，客户端分别能知道什么？
// book:42:title 是一个完整的键名，冒号只是便于人阅读的命名习惯。
// Lettuce 将 Java 调用编码为 Redis 命令发送到独立进程。
// 这里使用同步接口，当前线程会等响应，即便 Redis 的键值访问很快，也不能把网络往返当成一次本地
// Map.get。

public class 键的生命周期 {
    record Snapshot(String title, long secondsLeft, String afterExpiry, long missingTtl) {}

    // 每次调用只向临时实例发送命令，调用方仅在函数返回前使用连接。
    static <T> T withRedis(java.util.function.Function<
            io.lettuce.core.api.sync.RedisCommands<String, String>, T> action) throws Exception {
        try (var lab = new 临时缓存服务()) {
            var uri = RedisURI.Builder.redis(临时缓存服务.HOST, lab.port())
                    .withPassword(lab.password().toCharArray()).build();
            var client = RedisClient.create(uri);
            try (var connection = client.connect()) {
                return action.apply(connection.sync());
            } finally {
                client.shutdown();
            }
        }
    }

    // 先 GET 看到空，再 SET 写入，中间可能插入另一个客户端的操作。
    // NX 避免了这个窗口，但示例只演示一次条件写入，没有实现带所有权校验和安全释放的分布式锁。
    // 剩余秒数会随调试暂停而减少，断言时应检查范围。
    record WriteResult(String first, String second, String value) {}

    // NX 让写入仅在键缺失时成功。若先 GET 发现没有，再 SET，两个请求可能先后都判断为空。
    // 把条件与写入合进一条命令能消除这一步的竞争。
    // 它仍然不是完整的分布式锁协议，操作超过有效期或释放时误删别人的占位都要另外解决。
    static WriteResult reserve(String first, String second) throws Exception {
        return withRedis(commands -> {
            String key = "book:42:reader";
            String a = commands.set(key, first, SetArgs.Builder.nx().ex(60));
            String b = commands.set(key, second, SetArgs.Builder.nx().ex(60));
            return new WriteResult(a, b, commands.get(key));
        });
    }

    // SET 写入值，EX 同时给出秒数。TTL 正数表示剩余整秒，0 也可能仍未消失，-1
    // 表示键存在但没有到期时间，-2 表示目前不存在。
    // 单靠 -2 无法分辨它是从未写过、刚过期，还是被主动删除。
    // 示例使用 EXPIRE 0 主动移除，避免靠等待整整一分钟做测试。
    static Snapshot inspect(int lifetime) throws Exception {
        if (lifetime <= 0) throw new IllegalArgumentException("有效期必须大于零");
        return withRedis(commands -> {
            String key = "book:42:title";
            commands.set(key, "Java", SetArgs.Builder.ex(lifetime));
            String title = commands.get(key);
            long remaining = commands.ttl(key);
            // 不用休眠，立即让这个键过期。
            commands.expire(key, 0);
            return new Snapshot(title, remaining, commands.get(key), commands.ttl(key));
        });
    }

    // 公共类 临时缓存服务 仅在回环地址创建独立临时实例，使用动态端口与随机口令。
    // withRedis 建立 Lettuce 连接，将同步命令交给回调，最后依次释放连接、
    // 客户端线程和本次临时服务。已有 Redis 实例不会参与实验。
    // 接着运行同包的示例04 用三次阅读比较五种结构。检查读者去重与访问计数的差别。
    // 项目根目录执行 sh 脚本/运行.sh 13 00 04。
    public static void main(String[] args) throws Exception {
        示例01_有值与无期限.main(args);
        示例02_过期前后的读数.main(args);
        示例03_仅首次写入.main(args);
    }

    // 自测　把实验一的最后一步改成带 EX 的 SET。
    // 确认标题被更新且 TTL 仍为正数，避免断言它恰好等于 60。
}
