package learn.c11.s04;

import java.net.URI;
import java.net.http.HttpResponse;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.context.ConfigurableApplicationContext;
import tools.jackson.databind.json.JsonMapper;

import static org.junit.jupiter.api.Assertions.*;

class 报价接口测试 {
    private static ConfigurableApplicationContext server;
    private static URI url;
    private static final JsonMapper JSON = JsonMapper.builder().build();

    // 01. JUnit 在本类的第一个用例前启动一次真实 HTTP 服务。操作系统分配端口，测试互不依赖执行顺序。
    //     此处共享的是只读价格表。日后接入可写数据库时要重新考虑数据隔离。@AfterAll 统一关闭服务。
    @BeforeAll
    static void startServer() {
        server = 报价应用.start(0);
        url = 报价应用.endpoint(server);
    }

    @AfterAll
    static void stopServer() {
        if (server != null) server.close();
    }

    // 02. 像前端联调一样检查状态、媒体类型和正文。把期望 JSON 和实际响应都解析成树，避免字段顺序不同造成误报。
    //     这里的 JSON 只在测试端负责比较，服务端绑定请求用的是 Spring 配置的另一个映射器。
    private void check(String request, int status, String expected) throws Exception {
        HttpResponse<String> response = 报价应用.post(url, request);
        assertEquals(status, response.statusCode(), request);
        assertTrue(response.headers().firstValue("Content-Type").orElseThrow().startsWith("application/json"));
        assertEquals(JSON.readTree(expected), JSON.readTree(response.body()), request);
    }

    @Test
    void 报价按服务端单价计算并规范化编码() throws Exception {
        check("{\"sku\":\" TEA \",\"quantity\":2}", 200,
              "{\"sku\":\"TEA\",\"quantity\":2,\"unitPriceCents\":1990,\"totalCents\":3980}");
        check("{\"sku\":\"MILK\",\"quantity\":99}", 200,
              "{\"sku\":\"MILK\",\"quantity\":99,\"unitPriceCents\":650,\"totalCents\":64350}");
    }

    @Test
    void 合法请求也可能查不到商品() throws Exception {
        check("{\"sku\":\"UNKNOWN\",\"quantity\":1}", 404, "{\"code\":\"SKU_NOT_FOUND\"}");
    }

    // 03. 表单经常把 2 传成 "2"。浏览器看到同样的 400，服务器内部却可能停在转换或构造两个不同阶段。
    //     在报价请求的构造器打断点对照数字 0 与字符串 "2"，再检查控制器 create 有没有被调用。
    @Test
    void 拒绝缺失越界或类型错误的数量() throws Exception {
        for (String value : new String[]{"0", "-1", "100", "null", "1.5", "2.0", "2147483648", "\"2\"", "true"}) {
            check("{\"sku\":\"TEA\",\"quantity\":" + value + "}", 400, "{\"code\":\"INVALID_REQUEST\"}");
        }
        check("{\"sku\":\"TEA\"}", 400, "{\"code\":\"INVALID_REQUEST\"}");
    }

    @Test
    void 残缺正文与空编码返回参数错误() throws Exception {
        for (String body : new String[]{"{", "{}", "{\"sku\":\"   \",\"quantity\":2}", "{\"quantity\":1}"}) {
            check(body, 400, "{\"code\":\"INVALID_REQUEST\"}");
        }
    }

    @Test
    void 编码类型错误与重复字段都应在查价之前被拒绝() throws Exception {
        for (String sku : new String[]{"null", "123", "1.5", "true"}) {
            check("{\"sku\":" + sku + ",\"quantity\":2}", 400, "{\"code\":\"INVALID_REQUEST\"}");
        }
        check("{\"sku\":\"TEA\",\"quantity\":2,\"quantity\":3}", 400, "{\"code\":\"INVALID_REQUEST\"}");
    }

    @Test
    void 客户端不能夹带单价() throws Exception {
        check("{\"sku\":\"TEA\",\"quantity\":2,\"unitPriceCents\":1}", 400,
              "{\"code\":\"INVALID_REQUEST\"}");
    }
}
