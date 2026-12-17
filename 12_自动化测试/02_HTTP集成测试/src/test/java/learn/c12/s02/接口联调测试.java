package learn.c12.s02;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

// 对照 接口联调.java 的行为。
// 分别验证运算结果与 HTTP 契约，再测试缺失参数、非法文本和超过 int 上限的输入。
class 接口联调测试 {
    @Test
    void directCallChecksOnlyArithmetic() {
        var controller = new 接口联调();
        assertEquals(8L, controller.doubleValue(4).result());
        assertEquals(-6L, controller.doubleValue(-3).result());
    }

    // 把控制器路径临时改错再看这组断言。直接调用仍能算对，实际请求却无法到达目标方法。
    @Test
    void checksHttpContract() throws Exception {
        // 让服务器和客户端真实交换报文，读取序列化后的结果。
        try (var context = 接口联调.start()) {
            int port = 接口联调.port(context);
            var response = 接口联调.get(port, "/double?n=4");
            assertEquals(200, response.statusCode());
            assertTrue(response.headers().firstValue("Content-Type").orElseThrow().startsWith("application/json"));
            assertEquals("{\"result\":8}", response.body());
            var largest = 接口联调.get(port, "/double?n=2147483647");
            assertEquals(200, largest.statusCode());
            assertEquals("{\"result\":4294967294}", largest.body());
        }
    }

    @Test
    void rejectsMissingMalformedAndOversizedInput() throws Exception {
        try (var context = 接口联调.start()) {
            int port = 接口联调.port(context);
            for (String path : new String[]{"/double?n=bad", "/double", "/double?n=2147483648"}) {
                // 失败时同时报告具体样本，便于定位哪一种参数未被拒绝。
                assertEquals(400, 接口联调.get(port, path).statusCode(), path);
            }
        }
    }

    @Test
    void rejectsUnknownPath() throws Exception {
        try (var context = 接口联调.start()) {
            assertEquals(404, 接口联调.get(接口联调.port(context), "/doubles?n=4").statusCode());
        }
    }
}
