package learn.c11.s00;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

// 对照 应用启动.java 的行为。比较无姓名、多个姓名与带选项的输入，确认启动回调对位置参数的处理。
class 应用启动测试 {
    @Test
    void handlesMissingName() {
        assertEquals("Hello Java", 应用启动.greet());
        assertEquals("Hello Java", 应用启动.greet(" "));
    }

    @Test
    void greetsOnlyFirstName() {
        assertEquals("Hello Ada", 应用启动.greet("Ada"));
        assertEquals("Hello Ada", 应用启动.greet("Ada", "Lin"));
    }

    @Test
    void runnerReceivesBootArguments() {
        try (var app = org.springframework.boot.SpringApplication.run(应用启动.class, "--lang=zh", "Ada")) {
            var args = app.getBean(org.springframework.boot.ApplicationArguments.class);
            assertEquals(java.util.List.of("Ada"), args.getNonOptionArgs());
            assertEquals(java.util.List.of("zh"), args.getOptionValues("lang"));
            assertSame(app.getBean("runner"), app.getBean(org.springframework.boot.CommandLineRunner.class));
        }
    }
}
