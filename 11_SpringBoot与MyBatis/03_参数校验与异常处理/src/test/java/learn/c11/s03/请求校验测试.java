package learn.c11.s03;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

// 对照 请求校验.java 的行为。
// 缺失字段、空白姓名和损坏的 JSON 都要测试，区分绑定失败与约束校验失败。
class 请求校验测试 {
    @Test
    void rejectsBlankNames() throws Exception {
        try (var context = 请求校验.start()) {
            int port = 请求校验.port(context);
            for (String json : new String[]{"{}", "{\"name\":null}", "{\"name\":\" \"}"}) {
                var response = 请求校验.post(port, json);
                assertEquals(400, response.statusCode(), json);
                assertEquals("name required", response.body(), json);
            }
        }
    }

    @Test
    void malformedJsonFailsBeforeValidation() throws Exception {
        try (var context = 请求校验.start()) {
            var response = 请求校验.post(请求校验.port(context), "{");
            assertEquals(400, response.statusCode());
            assertNotEquals("name required", response.body());
        }
    }

    @Test
    void greetsValidName() throws Exception {
        try (var context = 请求校验.start()) {
            var ok = 请求校验.post(请求校验.port(context), "{\"name\":\"Ada\"}");
            assertEquals(200, ok.statusCode());
            assertEquals("Hello Ada", ok.body());
        }
    }
}
