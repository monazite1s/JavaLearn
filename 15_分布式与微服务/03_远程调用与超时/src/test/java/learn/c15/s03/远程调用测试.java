package learn.c15.s03;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

// 对照 远程调用.java 的行为。验证 404、503 与超时各自的结果。
// 不要要求总耗时与设置的超时毫秒数完全一致。
class 远程调用测试 {
    @Test
    void distinguishesHttpStatus() throws Exception {
        assertEquals("available", 远程调用.demo("/stock"));
        assertEquals("HTTP 503", 远程调用.demo("/busy"));
    }

    @Test
    void limitsReadWait() throws Exception {
        assertEquals("timeout", 远程调用.demo("/slow"));
    }

    @Test
    void distinguishesMissingResourceFromUnavailableService() throws Exception {
        assertEquals("HTTP 404", 远程调用.demo("/missing"));
        assertEquals("available", 远程调用.demo("/stock?page=1"));
    }
}
