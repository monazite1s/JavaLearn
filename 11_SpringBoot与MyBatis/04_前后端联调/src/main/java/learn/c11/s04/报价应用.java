package learn.c11.s04;

import org.springframework.boot.jackson.autoconfigure.JsonMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import tools.jackson.core.StreamReadFeature;
import tools.jackson.databind.cfg.CoercionAction;
import tools.jackson.databind.cfg.CoercionInputShape;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

// 01. 在根目录执行 sh 脚本/运行.sh 11 04。先读 main，再到报价接口的 create 方法跟踪一笔请求。
//     Spring Boot 启动内嵌 Web 服务器，从当前包向下扫描，找到 @RestController 和 @Service 标出的对象。
// 一份 JSON 能解析，为什么还可能被拒绝？
// 这一节用一份小请求划清传输和业务的边界。sku 表示商品代码，quantity 表示请求数量。
// TypeScript 的静态声明不能保证网络上发送的字段类型。
// 后端先决定允许哪些 JSON 形状，再检查字段值是否有效，最后查询代码是否存在。
//
// 看 strictInput 的配置。发现同一个 JSON 对象里出现重复键时拒绝读取。
// 目标为字符串时不接受把数字等值静默转换成文本。
// 数量的类型规则还要对照请求类和本模块的其他 Jackson 设置，不能把针对 String
// 的规则想成所有字段都一样。
//
// 请求记录类把缺失与零分开，允许的数量是 1 到 99。无法构造请求时走读取错误分支。
// 若请求已经有效但代码查不到，业务才返回 SKU_NOT_FOUND。
// 即便两种情况都没有金额，前端给用户的下一步提示也应不同。

@SpringBootApplication
public class 报价应用 {
    // 进阶选读。实测只关闭一般的标量转换，数字 123 仍可能被当成字符串商品编码，错误地返回 404。
    // 在本节的映射器里拒绝非文本标量转 String，并拒绝重复键，避免两个 quantity 悄悄以后一个为准。
    @Bean
    JsonMapperBuilderCustomizer strictInput() {
        return builder -> builder.enable(StreamReadFeature.STRICT_DUPLICATE_DETECTION)
                .withCoercionConfig(String.class, rules -> rules
                        .setCoercion(CoercionInputShape.Integer, CoercionAction.Fail)
                        .setCoercion(CoercionInputShape.Float, CoercionAction.Fail)
                        .setCoercion(CoercionInputShape.Boolean, CoercionAction.Fail));
    }

    static ConfigurableApplicationContext start(int port) {
        return SpringApplication.run(报价应用.class, "--server.address=127.0.0.1", "--server.port=" + port);
    }

    // 02. 传 0 是请操作系统挑一个空闲端口。等服务器真正启动后，才能从 Spring 环境中取到 local.server.port。
    //     服务只绑定 127.0.0.1，所以其他机器无法通过局域网连入。
    static URI endpoint(ConfigurableApplicationContext context) {
        int port = context.getEnvironment().getRequiredProperty("local.server.port", Integer.class);
        return URI.create("http://127.0.0.1:" + port + "/quotes");
    }

    // 03. 与 fetch 返回 Promise 不同，send 会阻塞当前线程等待响应。本例给每次请求设置五秒超时。
    //     能收到 400 或 404 也是一次成功的 HTTP 往返，仍要读取 statusCode，不能只靠 catch 判断业务成败。
    static HttpResponse<String> post(URI uri, String body) throws Exception {
        var request = HttpRequest.newBuilder(uri).timeout(Duration.ofSeconds(5))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body)).build();
        return HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());
    }

    public static void main(String[] args) throws Exception {
        String port = System.getenv("QUOTE_PORT");
        // 04. 只给手动联调那条命令设置 QUOTE_PORT。此分支的 main 返回后，服务器线程仍会继续接收请求。
        //     用 Ctrl+C 停止。若全局导出变量，批量执行入口时也会停在这里等待。
        if (port != null) {
            int number = Integer.parseInt(port);
            if (number < 0 || number > 65535) {
                throw new IllegalArgumentException("QUOTE_PORT 请填 0 到 65535 的整数");
            }
            var server = start(number);
            System.out.println("接收 POST " + endpoint(server) + "，按 Ctrl+C 停止");
            return;
        }
        // 05. try-with-resources 确保服务器启动后即使请求失败也能关闭 Spring 上下文。默认运行三次测试请求，成功后自动释放端口避免阻塞其他程序。
        try (var server = start(0)) {
            var url = endpoint(server);
            for (String json : new String[]{
                    "{\"sku\":\"TEA\",\"quantity\":2}",
                    "{\"sku\":\"TEA\",\"quantity\":0}",
                    "{\"sku\":\"UNKNOWN\",\"quantity\":2}"}) {
                var response = post(url, json);
                System.out.println(response.statusCode() + " " + response.body());
            }
        }
    }
}
