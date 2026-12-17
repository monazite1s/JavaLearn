package learn.c09.s02;

import java.net.*;
import java.net.http.*;
import java.time.Duration;
import com.sun.net.httpserver.HttpServer;
import java.nio.charset.StandardCharsets;

// 09.02　Java 从哪里读取页面，为什么重新请求 HTML 看不到用户刚才点击的次数？
// 在项目根目录运行 sh 脚本/运行.sh 09 02。对应断言在 页面状态测试.java。

// 点了几次按钮，后端能直接读到次数吗？
// 服务器读的是打包进类路径的 HTML 资源，发出去的是一份字节序列。
// 浏览器接收后建立 DOM 并执行脚本，脚本中的计数与当前页面实例一起变化。
// 浏览器里显示的运行状态和网络里下载的原始文档需要分开观察。
//
// 这份示例的处理器根据路径选择资源，没有把查询参数写入 HTML。
// 因此请求同一路径并附上参数，正文仍然相同。用 Java 客户端下载两遍只能证明服务返回了什么，
// 无法证明点击事件是否正常执行。
//
// 若需要跨设备看到同一计数，就需要定义事件提交接口、身份归属和重复提交策略，
// 再决定由数据库还是其他存储保留状态。浏览器刷新后能恢复与跨设备同步是两个需求，持久化范围各不相同。

// 再看底部的 script。浏览器执行到这里时，前面的按钮都已经存在。
// addEventListener 登记一个函数，等到 click 事件发生才调用。
// 若误写成直接传入 update(0)，初始化时就执行了更新，以后点击却没有可调用的函数。
public class 页面状态 {
    // update 先把新数字记回 clicks，再转成字符串赋给 total.value。
    // 假如只改显示，下一次仍从旧值算起，用户会发现怎么点都是 1。
    static HttpResponse<String> get(int port, String path) throws Exception {
        var uri = URI.create("http://127.0.0.1:" + port + path);
        var request = HttpRequest.newBuilder(uri).timeout(Duration.ofSeconds(5)).GET().build();
        return HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());
    }

    // 刚打开时 clicks 是数字 0。按「加 1」会计算 clicks + 1，调用 update(1)。
    static HttpResponse<String> request(String path) throws Exception {
        // Maven 将 src/main/resources 下的页面复制到类路径根目录。
        byte[] page;
        try (var input = 页面状态.class.getResourceAsStream("/点击计数器.html")) {
            if (input == null) throw new java.io.FileNotFoundException("/点击计数器.html");
            page = input.readAllBytes();
        }
        // 端口 0 让系统分配空闲端口。
        var server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/", exchange -> {
            try (exchange) {
                boolean found = exchange.getRequestURI().getPath().equals("/");
                byte[] bytes = found ? page : "missing".getBytes(StandardCharsets.UTF_8);
                exchange.getResponseHeaders().set("Content-Type", "text/html; charset=utf-8");
                exchange.sendResponseHeaders(found ? 200 : 404, bytes.length);
                exchange.getResponseBody().write(bytes);
            }
        });
        server.start();
        try {
            return get(server.getAddress().getPort(), path);
        } finally {
            server.stop(0);
        }
    }

    public static void main(String[] args) throws Exception {
        // 客户端只下载源码。浏览器还会解析标签、执行脚本。
        var response = request("/");
        System.out.printf("实验 GET / → %d %s%n", response.statusCode(),
            response.headers().firstValue("Content-Type").orElseThrow());
        response.body().lines().map(String::strip)
            .filter(line -> line.startsWith("<output") || line.startsWith("<button")
                || line.contains("addEventListener"))
            .forEach(System.out::println);

        // 查询串不会改变 HTML，未知路径则会被处理函数拒绝。
        var query = request("/?count=7");
        System.out.println("实验 带参数的源码相同=" + response.body().equals(query.body()));
        var missing = request("/unknown");
        System.out.printf("实验 GET /unknown → %d %s%n", missing.statusCode(), missing.body());
    }

    // 可以在浏览器开发者工具中选中输出元素，观察点击前后节点里的文本。再查看页面源代码，初始值依旧是零。
    // 浏览器修改的是内存里的节点，磁盘上的文件没有发生变化。
    // 由此也能解释为什么关闭再打开页面时，之前的次数没有保留下来。
    // 自测　加一个「加 2」按钮，复用 update。依次加 2、加 1、重置，应该得到 2、3、0。
}
