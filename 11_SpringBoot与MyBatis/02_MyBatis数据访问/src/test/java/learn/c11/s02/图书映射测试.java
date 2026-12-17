package learn.c11.s02;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

// 对照 图书映射.java 的行为。先核对读回的标题，再用重复主键确认原书名没有被覆盖。
class 图书映射测试 {
    @Test
    void bindsParameters() {
        try (var context = 图书映射.start()) {
            var mapper = 图书映射.prepare(context);
            assertEquals("Java", mapper.find(1));
            assertNull(mapper.find(99));
            assertNull(mapper.find(2));
            assertEquals(1, mapper.insert(2, "Ada's book"));
            assertEquals("Ada's book", mapper.find(2));
        }
    }

    @Test
    void duplicateIdDoesNotReplaceTitle() {
        try (var context = 图书映射.start()) {
            var mapper = 图书映射.prepare(context);
            assertThrows(org.springframework.dao.DuplicateKeyException.class,
                () -> mapper.insert(1, "duplicate"));
            assertEquals("Java", mapper.find(1));
        }
    }
}
