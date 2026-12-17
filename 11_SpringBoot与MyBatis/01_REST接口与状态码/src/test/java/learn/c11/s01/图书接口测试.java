package learn.c11.s01;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

// 对照 图书接口.java 的行为。核对状态码与响应正文，再分别验证记录缺失和格式错误。
class 图书接口测试 {
    @Test
    void checksHttpContract() throws Exception {
        try (var context = 图书接口.start()) {
            int port = 图书接口.port(context);
            var response = 图书接口.get(port, "/books/1");
            assertEquals(200, response.statusCode());
            assertTrue(response.headers().firstValue("Content-Type").orElseThrow().startsWith("application/json"));
            assertTrue(response.body().contains("Java"));
            assertTrue(response.body().contains("\"id\":1"));
        }
    }

    @Test
    void distinguishesMissingBookAndMalformedId() throws Exception {
        try (var context = 图书接口.start()) {
            int port = 图书接口.port(context);
            var missing = 图书接口.get(port, "/books/2");
            assertEquals(404, missing.statusCode());
            assertTrue(missing.body().isEmpty());
            assertEquals(400, 图书接口.get(port, "/books/abc").statusCode());
            assertEquals(400, 图书接口.get(port, "/books/2147483648").statusCode());
        }
    }
}
