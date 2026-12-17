package learn.c15.s02;

import com.sun.net.httpserver.HttpServer;
import java.nio.charset.StandardCharsets;
import java.net.*;
import java.net.http.*;
import java.time.Duration;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerResponse;
import org.springframework.cloud.gateway.server.mvc.handler.GatewayRouterFunctions;
import org.springframework.cloud.gateway.server.mvc.handler.HandlerFunctions;
import org.springframework.cloud.gateway.server.mvc.filter.BeforeFilterFunctions;
import org.springframework.core.env.Environment;

// 15.02　后端能直接访问的 /private 为什么在网关上得到 404？
// 在项目根目录运行 sh 脚本/运行.sh 15 02。对应断言在 请求转发测试.java。

// 直连有结果，为什么经过网关却收到 404？
// 网关对浏览器是服务端，对真实后端又是客户端。中间有两次独立的 HTTP 交互。
// 第一步是选择路由，第二步才是把匹配的请求交给目标。
// 要区分“压根没转发”和“转发了但后端找不到资源”，最可靠的线索是后端有没有收到对应路径。
//
// 不要把未配置路由误当作完整鉴权。如果后端还允许绕开入口直接访问，请求就不需要经过这里的过滤器。
// 生产部署还要约束网络可达范围、认证身份与服务自身的权限判断。

@SpringBootApplication
public class 请求转发 {
    @Bean
    RouterFunction<ServerResponse> books(Environment env) {
        // 看 route("books") 的声明，books 是路由标识。
        // GET 和 /api/books 限定了匹配条件。
        // 前置过滤器根据 lesson.backend 设置目的地址。
        // 查询串 page=2 不会改变这个路径，转发以后仍应检查后端收到的查询值。
        // /private 没有这条对外路由。
        // books 方法返回一个路由 Bean。
        // route 中的名字用于标识这条规则，客户端访问的路径由 GET 后面的参数决定。
        // 名字和网址恰好都出现 books，并不意味着框架会自动推导其中一个。
        return GatewayRouterFunctions.route("books")

            // 路径匹配 /api/books 时，前置过滤器从配置得到目标地址。
            // 这里没有添加重写路径的规则，所以后端仍能看见原路径。
            // HTTP 处理器负责实际发送请求，并把后端的响应交还调用方。
            .GET("/api/books", HandlerFunctions.http())
            .before(BeforeFilterFunctions.uri(env.getRequiredProperty("lesson.backend")))
            .build();
    }

    static HttpResponse<String> get(int port, String path) throws Exception {
        var uri = URI.create("http://127.0.0.1:" + port + path);
        var request = HttpRequest.newBuilder(uri).timeout(Duration.ofSeconds(5)).GET().build();
        return HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());
    }

    static HttpResponse<String> start(String path) throws Exception {
        return withServers((gateway, backend) -> get(gateway, path));
    }

    @FunctionalInterface
    interface Experiment<T> {
        T run(int gateway, int backend) throws Exception;
    }

    // 用同一个实验入口暴露两个不同的本地端口，方便核对转发路径。
    static <T> T withServers(Experiment<T> work) throws Exception {
        var backend = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        backend.createContext("/", exchange -> {
            try (exchange) {
                byte[] body = ("backend " + exchange.getRequestURI()).getBytes(StandardCharsets.UTF_8);
                exchange.sendResponseHeaders(200, body.length);
                exchange.getResponseBody().write(body);
            }
        });

        // 接着启动 Spring Boot 网关，同样使用随机端口。
        // 通过 local.server.port 取得的是网关实际监听的号码。
        // 客户端应连接这个入口，网关再访问先前启动的后端。
        // 若把网关自己的监听地址配置成转发目标，请求可能再次进入原来的路由。
        // 两个编号示例把后端端口也提供给客户端，只为了进行受控对照。
        backend.start();
        // 两个端口分别由操作系统选择，避免把网关自身用作后端。
        try (var app = SpringApplication.run(请求转发.class, "--server.address=127.0.0.1",
                "--server.port=0", "--lesson.backend=http://127.0.0.1:" + backend.getAddress().getPort())) {
            int gateway = app.getEnvironment().getRequiredProperty("local.server.port", Integer.class);
            return work.run(gateway, backend.getAddress().getPort());
        } finally {
            backend.stop(0);
        }
    }

    // 把查询串换成 page=2，路由仍然匹配。检查回显可以确认参数有没有到达下游。
    // 再换成 /private，当前网关找不到对应路由，响应 404。直接请求后端同一路径仍得到 200。
    // 这个差异也说明只在网关不配置某条路径，无法替代后端的访问控制。
    public static void main(String[] args) throws Exception {
        withServers((gateway, backend) -> {
            System.out.printf("实验 网关=%d，后端=%d%n", gateway, backend);
            for (String path : new String[]{"/api/books", "/api/books?page=2", "/private"}) {
                var response = get(gateway, path);
                System.out.printf("实验 GET %s → %d，正文=%s%n", path, response.statusCode(),
                    response.statusCode() == 200 ? response.body() : "未匹配路由");
            }
            return null;
        });
    }

    // 自测　将查询串改为 page=3&size=20，检查后端回显中两个值都存在，原来的路径保持不变。
}
