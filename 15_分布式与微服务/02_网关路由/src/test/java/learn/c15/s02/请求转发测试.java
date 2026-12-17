package learn.c15.s02;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

// 对照 请求转发.java 的行为。同时验证路由命中、未知路径以及查询参数透传，避免只检查网关状态码。
class 请求转发测试 {
    @Test
    void forwardsMatchingPath() throws Exception {
        var response = 请求转发.start("/api/books");
        assertEquals(200, response.statusCode());
        assertEquals("backend /api/books", response.body());
    }

    @Test
    void rejectsUnknownPath() throws Exception {
        assertEquals(404, 请求转发.start("/private").statusCode());
    }

    @Test
    void keepsQueryAndFiltersPathsBeforeForwarding() throws Exception {
        请求转发.withServers((gateway, backend) -> {
            assertNotEquals(gateway, backend);
            assertEquals("backend /api/books?page=2", 请求转发.get(gateway, "/api/books?page=2").body());
            assertEquals(200, 请求转发.get(backend, "/private").statusCode());
            assertEquals(404, 请求转发.get(gateway, "/private").statusCode());
            return null;
        });
    }
}
