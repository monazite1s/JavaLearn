package learn.c15.s01;

import org.apache.curator.x.discovery.*;

// 15.01 / 01　根目录执行 sh 脚本/运行.sh 15 01 01。
// 对照主例 服务注册与发现.java，这次只看“按服务名发现实例”。
public class 示例01_按服务名发现实例 {
    public static void main(String[] args) throws Exception {
        // 对比注册前后查询到的候选列表。调用者只认识服务名，真正发 HTTP 之前还需要选择一个实例和目标端口。

        // 按 books 查询得到 8080 和 8081 两个端口。
        // 服务名区分职责，实例标识区分同一服务的多个提供者。注册成功本身不能证明地址上正在提供 HTTP 服务。
        // 注册两个同名实例，再分别查询存在和不存在的服务。
        服务注册与发现.withClient(client -> {
            try (var services = ServiceDiscoveryBuilder.builder(String.class)
                    .client(client).basePath("/services").build()) {
                services.start();
                for (int port : new int[]{8080, 8081}) {
                    // 只登记地址，不在这些端口启动应用。
                    var entry = ServiceInstance.<String>builder().name("books").id("node-" + port)
                        .address("127.0.0.1").port(port).payload("v1").build();
                    services.registerService(entry);
                }
                for (String name : new String[]{"books", "orders"}) {
                    var ports = services.queryForInstances(name).stream().map(ServiceInstance::getPort).sorted().toList();
                    System.out.println(name + " 实例端口=" + ports);
                }
            }
            return null;
        });
    }
}
