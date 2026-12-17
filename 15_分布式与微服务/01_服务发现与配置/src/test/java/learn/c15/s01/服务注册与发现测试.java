package learn.c15.s01;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

// 对照 服务注册与发现.java 的行为。
// 验证注册与注销前后的实例数，旧版本写入被拒绝，重新读取后才能提交新的变更。
class 服务注册与发现测试 {
    @Test
    void discoversAndUnregisters() throws Exception {
        var result = 服务注册与发现.demo();
        assertEquals(1, result.registered());
        assertEquals(0, result.remaining());
    }

    @Test
    void rejectsStaleVersion() throws Exception {
        var config = 服务注册与发现.demo().config();
        assertEquals(0, config.initialVersion());
        assertEquals(1, config.version());
        assertEquals("green", config.value());
        assertTrue(config.staleRejected());
    }

    @Test
    void rereadingVersionAllowsNextWrite() throws Exception {
        服务注册与发现.withClient(client -> {
            var config = 服务注册与发现.update(client);
            var next = client.setData().withVersion(config.version())
                .forPath("/settings", "red".getBytes(java.nio.charset.StandardCharsets.UTF_8));
            assertEquals(2, next.getVersion());
            assertEquals("red", new String(client.getData().forPath("/settings"),
                java.nio.charset.StandardCharsets.UTF_8));
            return null;
        });
    }
}
