package learn.c09.s00;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

// 对照 请求与响应.java 的行为。
// 比较正文编码后的字节数和响应头，再对照相同路径带查询串与未知路径的状态。
class 请求与响应测试 {
    @Test
    void countsUtf8Bytes() throws Exception {
        var response = 请求与响应.request("/");
        assertEquals(200, response.statusCode());
        assertEquals("你好，HTTP", response.body());
        assertEquals(7, response.body().length());
        assertEquals(13, response.headers().firstValueAsLong("Content-Length").orElseThrow());
        assertTrue(response.headers().firstValue("Content-Type").orElseThrow().contains("utf-8"));
    }

    @Test
    void ignoresQueryWhenMatchingPath() throws Exception {
        assertEquals("你好，HTTP", 请求与响应.request("/?lang=en").body());
    }

    @Test
    void reportsUnknownPath() throws Exception {
        var response = 请求与响应.request("/unknown");
        assertEquals(404, response.statusCode());
        assertEquals("missing", response.body());
    }
}
