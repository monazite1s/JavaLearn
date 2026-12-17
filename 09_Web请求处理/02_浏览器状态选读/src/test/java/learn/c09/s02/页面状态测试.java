package learn.c09.s02;

import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

// 对照 页面状态.java 的行为。测试只检查 HTTP 返回的 HTML 与响应头。
// 浏览器里的按钮交互需要另外验证。
class 页面状态测试 {
    @Test
    void servesCounterPageAsUtf8() throws Exception {
        var response = 页面状态.request("/");
        assertEquals(200, response.statusCode());
        assertEquals("text/html; charset=utf-8", response.headers().firstValue("Content-Type").orElseThrow());
        try (var input = 页面状态测试.class.getResourceAsStream("/点击计数器.html")) {
            assertNotNull(input);
            assertEquals(new String(input.readAllBytes(), StandardCharsets.UTF_8), response.body());
        }
        assertTrue(response.body().contains("<h1>点击计数器</h1>"));
        assertTrue(response.body().contains(">加 1</button>"));
        assertTrue(response.body().contains(">重置</button>"));
    }

    @Test
    void queryDoesNotChangePage() throws Exception {
        var query = 页面状态.request("/?count=7");
        assertEquals(200, query.statusCode());
        assertEquals(页面状态.request("/").body(), query.body());
    }

    @Test
    void returnsMissingForUnknownPath() throws Exception {
        var response = 页面状态.request("/unknown");
        assertEquals(404, response.statusCode());
        assertEquals("missing", response.body());
    }
}
