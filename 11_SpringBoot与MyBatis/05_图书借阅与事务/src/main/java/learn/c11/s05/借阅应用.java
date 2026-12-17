package learn.c11.s05;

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

// 同一个 409，怎样确认服务真的守住了库存？
// 追一条成功请求。路径给出书号，正文给出读者。
// 接口先完成类型转换与校验，服务进入事务，映射层用 available > 0 限制扣减，
// 再用书号和读者写借阅记录。把余额检查合进 UPDATE，能防止两个请求都拿旧的查询结果当成预留。
//
// 这里有两种容易混淆的重复。一份 JSON 里写了两次 reader，属于单次请求读取问题。
// 两份相同请求都合法，属于数据库业务约束问题。后者的测试至少核对响应、可借数量和借阅记录数。
// 如果在事务内捕获错误后正常返回，还要重新检查回滚条件。

// 11.05　运行 sh 脚本/运行.sh 11 05。图书初始有 2 本，读者 Ada 连借两次，应只扣掉 1 本。
// 先读 main，再跟进图书接口、借阅服务与图书映射。借阅接口测试还会直接查数据库。
// 应用从这个包向下扫描控制器和服务。MyBatis 为 @Mapper 接口创建代理，执行方法上声明的 SQL。
@SpringBootApplication
public class 借阅应用 {
    // 和 11.04 一样，拒绝重复键及用数字冒充字符串。请求只接收一个真正的文本字段 reader。
    @Bean
    JsonMapperBuilderCustomizer strictInput() {
        return builder -> builder.enable(StreamReadFeature.STRICT_DUPLICATE_DETECTION)
                .withCoercionConfig(String.class, rules -> rules
                        .setCoercion(CoercionInputShape.Integer, CoercionAction.Fail)
                        .setCoercion(CoercionInputShape.Float, CoercionAction.Fail)
                        .setCoercion(CoercionInputShape.Boolean, CoercionAction.Fail));
    }

    static ConfigurableApplicationContext start(int port) {
        return SpringApplication.run(借阅应用.class, "--server.address=127.0.0.1", "--server.port=" + port);
    }

    // 每次测试都向系统申请空闲端口。服务器真正启动后 local.server.port 才是实际端口。
    static URI endpoint(ConfigurableApplicationContext server) {
        int port = server.getEnvironment().getRequiredProperty("local.server.port", Integer.class);
        return URI.create("http://127.0.0.1:" + port + "/books/");
    }

    // body 为空引用时发 GET，提供 JSON 时发 POST。这里用 JDK 自带客户端模拟前端，服务端走真实 HTTP。
    private static final HttpClient CLIENT = HttpClient.newHttpClient();

    static HttpResponse<String> send(URI base, int id, String body) throws Exception {
        URI url = base.resolve(id + (body == null ? "" : "/loans"));
        var request = HttpRequest.newBuilder(url).timeout(Duration.ofSeconds(5));
        if (body != null) {
            request.header("Content-Type", "application/json")
                   .POST(HttpRequest.BodyPublishers.ofString(body));
        }
        return CLIENT.send(request.build(), HttpResponse.BodyHandlers.ofString());
    }

    // 再让 Ada 请求一次。初始 2，经第一次提交剩 1。
    // 第二次 UPDATE 暂时改为 0，INSERT 才因同一读者与书号的组合已存在而失败。
    // 异常穿过事务代理，数据库撤销这次未提交的扣减。接口把失败翻译为 409，重新查询应仍为 1。
    public static void main(String[] args) throws Exception {
        // 指定端口时保持服务运行，方便在另一个终端里试不同的请求。默认执行完请求后自动关闭。
        String port = System.getenv("LIBRARY_PORT");
        if (port != null && !port.isBlank()) {
            System.out.println("联调地址 " + endpoint(start(Integer.parseInt(port))));
            return;
        }

        // 01　第一次 GET 读初始值。两次相同的 POST 分别得到 201、409，最后 GET 应只少一本。
        try (var server = start(0)) {
            URI base = endpoint(server);
            String ada = "{\"reader\":\"Ada\"}";
            for (String input : new String[]{null, ada, ada, null}) {
                var response = send(base, 1, input);
                System.out.println(response.request().method() + " " + response.statusCode() + " " + response.body());
            }
        }
    }
}
