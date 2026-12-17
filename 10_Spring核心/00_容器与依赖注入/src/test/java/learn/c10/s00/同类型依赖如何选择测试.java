package learn.c10.s00;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import org.springframework.context.annotation.AnnotationConfigApplicationContext;

class 同类型依赖如何选择测试 {
    @Test void 直接按类型查找与按限定符注入得到不同结果() {
        try (var context = new AnnotationConfigApplicationContext(示例03_同类型依赖如何选择.Wiring.class)) {
            assertEquals(2, 示例03_同类型依赖如何选择.ambiguousCandidates(context));
            var page = context.getBean(示例03_同类型依赖如何选择.Page.class);
            assertEquals("《集合》", page.render());
            assertSame(context.getBean("chinese"), page.catalog());
        }
    }
}
