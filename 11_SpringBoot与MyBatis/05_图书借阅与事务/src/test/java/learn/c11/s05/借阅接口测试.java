package learn.c11.s05;

import org.junit.jupiter.api.*;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.jdbc.core.JdbcTemplate;
import tools.jackson.databind.json.JsonMapper;

import java.net.URI;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.Map;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;

class 借阅接口测试 {
    private static ConfigurableApplicationContext server;
    private static URI base;
    private static JdbcTemplate db;
    private static final JsonMapper JSON = JsonMapper.builder().build();

    @BeforeAll
    static void start() {
        server = 借阅应用.start(0);
        base = 借阅应用.endpoint(server);
        db = server.getBean(JdbcTemplate.class);
    }

    @AfterAll
    static void stop() {
        if (server != null) server.close();
    }

    @BeforeEach
    void reset() {
        // HTTP 处理运行在服务端线程，不能靠测试线程上的事务来撤销服务已提交的操作。
        // 这里仅操作本节专用 H2。每次清空借阅并恢复两本，单独运行任意一个测试也应通过。
        db.update("DELETE FROM loans");
        db.update("UPDATE books SET available=2 WHERE id=1");
    }

    private int loans() {
        return db.queryForObject("SELECT COUNT(*) FROM loans", Integer.class);
    }

    private HttpResponse<String> get(int id) throws Exception {
        return 借阅应用.send(base, id, null);
    }

    private HttpResponse<String> post(int id, String reader) throws Exception {
        return 借阅应用.send(base, id, JSON.writeValueAsString(Map.of("reader", reader)));
    }

    private void check(HttpResponse<String> response, int status, Object expected) {
        assertEquals(status, response.statusCode(), response.body());
        assertTrue(response.headers().firstValue("Content-Type").orElseThrow().startsWith("application/json"));
        assertEquals(JSON.valueToTree(expected), JSON.readTree(response.body()));
    }

    private void book(HttpResponse<String> response, int status, int available) {
        check(response, status, Map.of("id", 1, "title", "Java", "available", available));
    }

    private void error(HttpResponse<String> response, int status, String code) {
        check(response, status, Map.of("code", code));
    }

    @Test
    void 成功与回滚() throws Exception {
        book(get(1), 200, 2);
        book(post(1, "Ada"), 201, 1);
        // 同一姓名两边加空格，服务仍应识别为同一个人。只检查 409 无法发现一次多扣。
        error(post(1, " Ada "), 409, "ALREADY_BORROWED");
        book(get(1), 200, 1);
        assertEquals(1, loans());
    }

    @Test
    void 校验与缺失() throws Exception {
        error(post(1, "  "), 400, "INVALID_REQUEST");
        error(post(1, "a".repeat(33)), 400, "INVALID_REQUEST");
        error(post(99, "Ada"), 404, "BOOK_NOT_FOUND");
        book(get(1), 200, 2);
        assertEquals(0, loans());
    }

    @Test
    void 售罄() throws Exception {
        book(post(1, "Ada"), 201, 1);
        book(post(1, "Lin"), 201, 0);
        error(post(1, "Bao"), 409, "NO_COPIES");
        book(get(1), 200, 0);
        assertEquals(2, loans());
    }

    @Test
    void 非法正文不会写入借阅表() throws Exception {
        for (String json : List.of("{}", "{", "{\"reader\":42}", "{\"reader\":\"A\",\"reader\":\"B\"}",
                                   "{\"reader\":\"Ada\",\"available\":9}")) {
            error(借阅应用.send(base, 1, json), 400, "INVALID_REQUEST");
        }
        error(get(99), 404, "BOOK_NOT_FOUND");
        book(get(1), 200, 2);
        assertEquals(0, loans());
    }

    @Test
    void 两位读者同时申请最后一本() throws Exception {
        db.update("UPDATE books SET available=1 WHERE id=1");
        var pool = Executors.newFixedThreadPool(2);
        var start = new CyclicBarrier(2);
        try {
            // 屏障让两位读者一起出发。网络调度顺序不确定，检查成功与失败的数量，不指定谁赢。
            var a = pool.submit(() -> { start.await(5, TimeUnit.SECONDS); return post(1, "Ada"); });
            var b = pool.submit(() -> { start.await(5, TimeUnit.SECONDS); return post(1, "Lin"); });
            var replies = List.of(a.get(10, TimeUnit.SECONDS), b.get(10, TimeUnit.SECONDS));
            assertEquals(List.of(201, 409), replies.stream().map(HttpResponse::statusCode).sorted().toList());
            for (var response : replies) {
                if (response.statusCode() == 201) book(response, 201, 0);
                else error(response, 409, "NO_COPIES");
            }
            book(get(1), 200, 0);
            assertEquals(1, loans());
        } finally {
            pool.shutdownNow();
        }
    }
}
