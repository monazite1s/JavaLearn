package learn.c09.s00;

import java.net.*;
import java.net.http.*;
import java.time.Duration;
import com.sun.net.httpserver.HttpServer;
import java.nio.charset.StandardCharsets;

// 09.00　响应正文只有 7 个 UTF-16 代码单元，
// 为什么 Content-Length 却是 13？
// 在项目根目录运行 sh 脚本/运行.sh 09 00。对应断言在 请求与响应测试.java。

// 地址栏相近的两个请求，服务器怎样区分？
// 只看请求目标。/ 和 /?q=java 的路径都是 /，第二个多了查询字符串。
// /books?q=java 的路径则是 /books。
// 服务在根路径创建上下文后，还在处理器内做了一次精确比较，所以本例即便进入同一个回调，也可能主动返回
// 404。
//
// 服务绑定到回环地址，端口填 0 表示让系统挑可用端口。客户端要先从已创建的服务读出实际端口再发送请求。
// 这里 send 会阻塞调用者直到按所选 BodyHandler 得到响应，最后还要停止服务。
// 这个 main 运行完后并没有持续监听一个固定端口。

public class 请求与响应 {
    static HttpResponse<String> get(int port, String path) throws Exception {
        // 试着把第二次请求写成一行。方法是 GET，请求目标是 /?lang=en。问号前是路径，后面是查询串。
        // 客户端把它们一起发送，服务器可以分别读取。
        // 注意 HttpClient.send 会等响应回来，五秒超时是为了避免一直等待。
        // 拿到 404 也能读响应，连接不上时才可能连状态码都拿不到。
        var uri = URI.create("http://127.0.0.1:" + port + path);
        var request = HttpRequest.newBuilder(uri).timeout(Duration.ofSeconds(5)).GET().build();
        return HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());
    }

    static HttpResponse<String> request(String path) throws Exception {
        // 端口 0 让系统分配空闲端口。
        var server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);

        // createContext 注册根路径的处理函数，它也会接到以斜杠开头的其他路径。
        // 代码用 getPath 再做一次精确判断。因此前两次都命中根路径，第三次进入 missing 分支。
        server.createContext("/", exchange -> {
            try (exchange) {
                boolean found = exchange.getRequestURI().getPath().equals("/");
                String page = "你好，HTTP";

                // 处理函数选好文本，按 UTF-8 编码。
                // 这里两个汉字和一个全角逗号各占三个字节，四个英文字母各占一个字节，所以共十三个。
                // Java 的 length 统计 UTF-16 代码单元，在本例得到七。
                // 响应头报告线上传输的字节数，不能直接使用 String.length()。
                byte[] bytes = (found ? page : "missing").getBytes(StandardCharsets.UTF_8);

                // 先设置 Content-Type，再发状态码和字节长度，最后写正文。
                // 若把七当作承诺发送的长度，实际写出的十三个字节就会超过限制。更换字符集时也要一起检查响应头和实际编码。
                exchange.getResponseHeaders().set("Content-Type", "text/plain; charset=utf-8");
                // 写回中文正文时先按 UTF-8 编码。String.length 统计 UTF-16 码元，
                // sendResponseHeaders 需要正文的字节数。只用英文字母测试容易漏掉错误。
                // Content-Type 说明如何解释字节，Content-Length 说明传输的正文长度，
                // 两者职责不同。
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
        // 先比较路径和查询串，再比较正文长度的两种单位。
        for (String path : new String[]{"/", "/?lang=en", "/unknown"}) {
            var response = request(path);
            var headers = response.headers();
            System.out.printf("实验 GET %s → %d %s%n", path, response.statusCode(), response.body());
            System.out.printf("  类型=%s，字符串长度=%d，Content-Length=%d，实际字节=%d%n",
                headers.firstValue("Content-Type").orElseThrow(), response.body().length(),
                headers.firstValueAsLong("Content-Length").orElseThrow(),
                response.body().getBytes(StandardCharsets.UTF_8).length);
        }
    }

    // 自测　暂时把正文换成「学A」，先预测长度再改测试。应看到字符串长度 2、传输字节数 4。
    // 恢复原文后重新运行。
}
