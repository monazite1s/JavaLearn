package learn.c15.s03;

import com.sun.net.httpserver.HttpServer;
import java.nio.charset.StandardCharsets;
import java.net.*;
import java.util.concurrent.*;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.*;

// 15.03　收到 HTTP 503 和等待到读超时，分别掌握了什么事实？
// 在项目根目录运行 sh 脚本/运行.sh 15 03。对应断言在 远程调用测试.java。

// 收到 503、等到超时和连接失败分别说明什么？
// 连接超时限制建立连接的等待，读取超时约束已连接后等待数据的过程。
// 一次远程调用还可能经历地址解析、连接池等待和重试。
// 单独一个 readTimeout 并不能替整个操作设定严格的端到端截止时间。
//
// RestClient.retrieve 处理错误状态时会进入异常路径。
// 若收到 HTTP 503，至少有一方明确发回了这个状态。
// 若底层抛 SocketTimeoutException，它本身不保证发生在连接还是读取。
// 本例先建立本机连接，让 /slow 在响应前等待门闩，才把延迟限定在读取阶段。
//
// 不要把 timeout 自动翻译成“业务失败”。
// 已知幂等的读取可以在总预算内有限重试，明确的输入错误应先修正请求。
// 涉及写入时，应携带稳定业务编号，并能查询此前的结果，否则重试可能产生两笔操作。

public class 远程调用 {
    static String call(int port, String path, int readMillis) {
        // 接着看 call。请求工厂把建立连接的等待上限设为两秒，另外指定读取等待时间。
        // 慢路径实验使用 250 毫秒的读取超时。
        // 两者限制的阶段不同，不能简单把某个设置解释为整段代码必须在这个时间内结束。
        // 类加载、创建服务器、关闭资源也都要花时间。
        var factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(2000);
        factory.setReadTimeout(readMillis);

        // RestClient 构造 GET 请求，retrieve 后调用 body 才实际取回并转换结果。
        // 成功时客户端得到服务端写入的文本。
        var client = RestClient.builder().requestFactory(factory)
            .baseUrl("http://127.0.0.1:" + port).build();
        try {
            return client.get().uri(path).retrieve().body(String.class);

        // 对 404 和 503，服务端已经给出了完整 HTTP 状态。
        // 框架抛出的 RestClientResponseException 仍带有状态码，
        // 因此调用方可以区分资源不存在和暂时繁忙。
        } catch (RestClientResponseException error) {
            return "HTTP " + error.getStatusCode().value();

        // 读取超时时，代码捕获 ResourceAccessException 并检查底层原因。
        // 只有 SocketTimeoutException 才转换成 timeout。
        // 其他通信错误保留原异常，避免错误地把所有故障都归因于等待太短。
        // 这个简单分类没有进一步区分连接超时和读取超时，慢路径是通过控制服务端行为来复现后者。
        } catch (ResourceAccessException error) {
            if (error.getCause() instanceof SocketTimeoutException) return "timeout";
            throw error;
        }
    }

    static String demo(String path) throws Exception {
        return demo(path, path.equals("/slow") ? 250 : 3000);
    }

    static String demo(String path, int readMillis) throws Exception {
        var server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        var release = new CountDownLatch(1);
        server.createContext("/", exchange -> {
            try (exchange) {
                String route = exchange.getRequestURI().getPath();
                if (route.equals("/slow")) {
                    // 不发送响应头，直到客户端超时并执行清理。
                    release.await(5, TimeUnit.SECONDS);
                    return;
                }
                int status = switch (route) {
                    case "/stock" -> 200;
                    case "/busy" -> 503;
                    default -> 404;
                };
                byte[] bytes = (status == 200 ? "available" : "unavailable").getBytes(StandardCharsets.UTF_8);
                exchange.getResponseHeaders().set("Content-Type", "text/plain");
                exchange.sendResponseHeaders(status, bytes.length);
                exchange.getResponseBody().write(bytes);
            } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
            }
        });
        server.start();
        try {
            return call(server.getAddress().getPort(), path, readMillis);
        } finally {
            release.countDown();
            server.stop(0);
        }
    }

    public static void main(String[] args) throws Exception {
        for (String path : new String[]{"/stock", "/missing", "/busy", "/slow"}) {
            long start = System.nanoTime();
            String result = demo(path);
            // 这里测到的是整个实验耗时，包含本地服务器启动和清理。
            long elapsed = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);
            System.out.printf("实验 GET %s → %s，总耗时=%d ms%n", path, result, elapsed);
        }
    }

    // 自测　新增 /gone 并返回 410。
    // 核对客户端能显示 HTTP 410，而且不会触发当前的 503 重试。
}
