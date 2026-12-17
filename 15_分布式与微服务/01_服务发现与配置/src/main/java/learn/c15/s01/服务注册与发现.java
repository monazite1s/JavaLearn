package learn.c15.s01;

import org.apache.curator.test.InstanceSpec;
import org.apache.curator.test.TestingServer;
import org.apache.curator.framework.*;
import org.apache.curator.retry.RetryOneTime;
import org.apache.curator.x.discovery.*;
import org.apache.zookeeper.KeeperException;
import org.apache.zookeeper.data.Stat;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.nio.charset.StandardCharsets;

// 15.01　为什么查询服务要按名称，修改配置还要携带版本号？
// 在项目根目录运行 sh 脚本/运行.sh 15 01。对应断言在 服务注册与发现测试.java。

// 拿到服务名以后，怎样找到地址并避免覆盖别人改的配置？
// 服务名是逻辑身份，实例地址是一次部署的落点。一个名字可以关联多份实例。
// 提供者登记地址，调用者查询候选，再由选择策略确定连哪台机器。
// 这里查 books 的实例数量从 1 变到 0，验证了注册和注销。
// 登记成功只说明目录中有条目，无法保证下一毫秒 HTTP 仍可达。
//
// 冲突后重新读取最新内容，再决定合并、放弃或有限重试。
// 盲目拿到新版本后重放旧内容，虽然可能通过版本检查，却破坏了检查原本要守住的意图。
// 实验只用单节点，不演示集群选举。

public class 服务注册与发现 {
    record Config(int initialVersion, int version, String value, boolean staleRejected) {}
    record Result(int registered, int remaining, Config config) {}

    // 配置更新还要回答谁读到了哪一版。读 blue 时同时保存 Stat 里的版本号。
    // 写 green 时附带旧版本，ZooKeeper 只有确认版本仍匹配才接受并增加版本。
    // 再拿第一次的版本写 red 就会发生冲突，避免无声覆盖别人的更新。
    // update 在 /settings 创建值为 blue 的节点，
    // 再通过 storingStatIn 取出数据对应的版本零。
    // 读值时一并取得版本，可以明确这份内容对应哪次写入。
    static Config update(CuratorFramework client) throws Exception {
        String path = "/settings";
        client.create().forPath(path, "blue".getBytes(StandardCharsets.UTF_8));
        var old = new Stat();
        client.getData().storingStatIn(old).forPath(path);

        // 第一次更新带上条件「版本仍为零」，服务端接受 green 并递增版本。
        // 模拟另一个写入者仍拿着版本零，要求改为 red，就会收到 BadVersionException。
        client.setData().withVersion(old.getVersion()).forPath(path, "green".getBytes(StandardCharsets.UTF_8));
        boolean rejected = false;
        try {
            // 模拟另一个读过相同版本的客户端，防止它覆盖刚写入的值。
            client.setData().withVersion(old.getVersion()).forPath(path, "red".getBytes(StandardCharsets.UTF_8));

        // 常见错误是捕获冲突后立刻无条件覆盖。这样虽然不再报错，却丢掉了版本比较原本要保护的更新。
        // 另一个错误是把注销实例与删除配置绑在一起，实例下线并不表示所有使用者都不需要这份配置。
        } catch (KeeperException.BadVersionException expected) {
            rejected = true;
        }

        // 重新读取后应看到版本一和 green。第二个编号实验在重新检查内容后追加标记，写入时使用新读到的版本。
        // 若期间又有第三方修改，这次条件仍可能不满足，实际系统需要决定重试上限或报告冲突。
        var current = new Stat();
        byte[] value = client.getData().storingStatIn(current).forPath(path);
        return new Config(old.getVersion(), current.getVersion(), new String(value, StandardCharsets.UTF_8), rejected);
    }

    // demo 在 /services 下启动服务发现组件。
    // 登记时提供服务名 books、回环地址、端口和附加信息。
    // 调用者用服务名查询，拿到一组实例，再自行决定用哪一个。
    // 实例身份和服务名要分开，同名实例可以有多个，编号却要能区分它们。
    // 示例中的 8080 和 8081 只是登记数据，没有在这些端口启动图书服务。
    // 能查到地址也无法证明接口已经健康。
    static Result demo() throws Exception {
        return withClient(client -> {
            try (var discovery = ServiceDiscoveryBuilder.builder(String.class)
                    .client(client).basePath("/services").build()) {
                discovery.start();
                var instance = ServiceInstance.<String>builder().name("books").address("127.0.0.1")
                    .port(8080).payload("v1").build();
                discovery.registerService(instance);
                int registered = discovery.queryForInstances("books").size();
                var config = update(client);
                discovery.unregisterService(instance);
                return new Result(registered, discovery.queryForInstances("books").size(), config);
            }
        });
    }

    @FunctionalInterface
    interface Experiment<T> {
        T run(CuratorFramework client) throws Exception;
    }

    // 实验共享同一套启动和回收逻辑，每次使用独立的临时服务。
    static synchronized <T> T withClient(Experiment<T> work) throws Exception {
        String workers = "zookeeper.nio.numWorkerThreads";
        String selectors = "zookeeper.nio.numSelectorThreads";
        String previousWorkers = System.setProperty(workers, "2");
        String previousSelectors = System.setProperty(selectors, "1");
        try {
            var spec = new InstanceSpec(null, -1, -1, -1, true, -1, 1000, 10,
                Map.of("clientPortAddress", "127.0.0.1", "admin.enableServer", "false"), "127.0.0.1");
            try (var server = new TestingServer(spec, true);
                 var client = CuratorFrameworkFactory.newClient(server.getConnectString(),
                     6000, 3000, new RetryOneTime(100))) {
                client.start();
                if (!client.blockUntilConnected(5, TimeUnit.SECONDS)) {
                    throw new IllegalStateException("ZooKeeper connection timed out");
                }
                return work.run(client);
            }
        } finally {
            restore(workers, previousWorkers);
            restore(selectors, previousSelectors);
        }
    }

    private static void restore(String key, String value) {
        if (value == null) System.clearProperty(key);
        else System.setProperty(key, value);
    }

    public static void main(String[] args) throws Exception {
        var result = demo();
        System.out.printf("实验 注册后实例=%d，注销后实例=%d%n", result.registered(), result.remaining());
        var config = result.config();
        System.out.printf("实验 配置版本 %d → %d，当前值=%s，旧版本写入被拒绝=%s%n",
            config.initialVersion(), config.version(), config.value(), config.staleRejected());
    }

    // 自测　在首个编号示例中只注销端口 8080 的实例。再次查询 books 应只剩 8081。
}
