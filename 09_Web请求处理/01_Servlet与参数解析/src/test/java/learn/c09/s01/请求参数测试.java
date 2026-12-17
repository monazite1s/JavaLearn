package learn.c09.s01;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

// 对照 请求参数.java 的行为。比较合法姓名、空白姓名和其他路径。路径未匹配时不会执行问候代码。
class 请求参数测试 {
    @Test
    void decodesNames() throws Exception {
        var response = 请求参数.request("?name=Ada");
        assertEquals(200, response.statusCode());
        assertEquals("Hello Ada", response.body());
        assertEquals("Hello 小 林", 请求参数.request("?name=%E5%B0%8F+%E6%9E%97").body());
    }

    @Test
    void rejectsMissingOrBlankName() throws Exception {
        for (String query : new String[]{"", "?name=", "?name=%20"}) {
            var response = 请求参数.request(query);
            assertEquals(400, response.statusCode(), query);
            assertEquals("", response.body());
        }
    }

    @Test
    void skipsGreetingForOtherPaths() throws Exception {
        assertEquals(404, 请求参数.requestPath("/other?name=Ada").statusCode());
    }
}
