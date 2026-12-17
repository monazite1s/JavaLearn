package learn.c13.s00;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

class 阅读记录的五种结构测试 {
    @Test void 访问次数和独立读者数不同() throws Exception {
        var r = 示例04_阅读记录的五种结构.inspect();
        assertEquals("Java", r.title());
        assertEquals("zh", r.language());
        assertEquals(List.of("Ada","Lin","Ada"), r.history());
        assertEquals(2L, r.readers());
        assertEquals(3.0, r.views());
        assertEquals(List.of("book:7","book:42"), r.ascending());
    }
}
