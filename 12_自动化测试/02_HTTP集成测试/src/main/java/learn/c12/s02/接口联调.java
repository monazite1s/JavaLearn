package learn.c12.s02;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import java.net.*;
import java.net.http.*;
import java.time.Duration;
import org.springframework.web.bind.annotation.*;
import org.springframework.context.ConfigurableApplicationContext;

// 12.02　直接调用方法得到正确数字，为什么仍有必要启动 HTTP 服务？
// 在项目根目录运行 sh 脚本/运行.sh 12 02。对应断言在 接口联调测试.java。

// 直接调用和真实 HTTP 各遗漏什么？
// 直接调用 doubleValue(4) 只证明计算和返回对象符合要求。
// 客户端请求 /double?n=4 还要经过端口监听、路由、参数类型转换、控制器执行、响应序列化。
// 任意一步改变，方法级测试可能仍然通过。
//
// 从客户端按顺序检查。先看状态，再确认媒体类型和正文内容。
// 输入 bad、漏传 n 或传 2147483648 都无法绑定成这里的 int。
// 结果虽然用 long 接收，参数的范围却没有因此扩大。多一个 s 的路径则连方法都找不到。
//
// 测试启动独立上下文，向系统取得随机端口，最后关闭服务。这能避免固定端口冲突。
// 它覆盖本机 HTTP 和 Spring MVC，仍未经过线上反向代理、真实浏览器与跨域策略。
// 失败时先比较哪一层的证据发生变化。

@SpringBootApplication
@RestController
public class 接口联调 {
    record Answer(long result) {}

    // GET 请求把数字四放在查询参数 n 中。框架匹配路径，找到控制器，把字符串转换为整数，然后调用方法。
    // 返回对象还要经过消息转换器编码成 JSON，最后才能由客户端读取。
    @GetMapping("/double")
    public Answer doubleValue(@RequestParam("n") int n) {
        // 左操作数先提升为 long，乘法本身就使用更宽的范围。
        return new Answer(2L * n);
    }

    // start 创建应用上下文并在本机建立监听端口。配置值零表示由操作系统分配。
    // 等启动完成后，读取实际端口，客户端才能向正确的地址发送请求。
    // 每个需要服务的测试都用资源管理语句包围上下文，即使中途断言失败也会关闭服务。
    static ConfigurableApplicationContext start() {
        // 每次选择空闲端口，关闭上下文时一并关闭服务器。
        return SpringApplication.run(接口联调.class, "--server.address=127.0.0.1", "--server.port=0");
    }

    static int port(ConfigurableApplicationContext context) {
        return context.getEnvironment().getRequiredProperty("local.server.port", Integer.class);
    }

    // 先断言 200，再检查 Content-Type，最后核对正文。
    // 只验证正文里有没有数字八，可能把错误页面中的无关数字也认作成功。
    // 这里约定单字段的紧凑 JSON，如以后要支持多种排版，可以解析后再按字段断言。
    static HttpResponse<String> get(int port, String path) throws Exception {
        var uri = URI.create("http://127.0.0.1:" + port + path);
        var request = HttpRequest.newBuilder(uri).timeout(Duration.ofSeconds(5)).GET().build();
        return HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());
    }

    // 缺参数、无法解析的文本以及超出 int 上限的数字都应该得到 400。
    // 拼错路径时根本没有匹配接口，应该得到 404。把这两类失败拆开，测试报告能直接指明先检查绑定还是路由。
    public static void main(String[] args) throws Exception {
        // 第一层只调用方法，第二层让实际请求穿过参数绑定和 JSON 编码。
        System.out.println("实验 普通 Java 方法=" + new 接口联调().doubleValue(4));
        try (var context = start()) {
            int port = port(context);
            for (String path : new String[]{"/double?n=4", "/double?n=2147483647",
                    "/double?n=bad", "/double", "/doubles?n=4"}) {
                var response = get(port, path);
                System.out.printf("实验 GET %s → %d，类型=%s%n", path, response.statusCode(),
                    response.headers().firstValue("Content-Type").orElse("未指定"));
                if (response.statusCode() == 200) System.out.println("实验 响应正文=" + response.body());
            }
        }
    }

    // 自测　增加最小整数 -2147483648 的请求，断言状态为 200、结果为 -4294967296。
    // 再减一作为输入时应返回 400。
}
