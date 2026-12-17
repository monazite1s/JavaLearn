package learn.c02.s01;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;

class 记录类与防御性复制测试 {
    @Test void 构造后两端都不能改到快照() {
        var input = new ArrayList<>(List.of("Java"));
        var result = new 示例04_记录类与防御性复制.Snapshot(input);
        input.clear();
        assertEquals(List.of("Java"),result.tags());
        assertThrows(UnsupportedOperationException.class, () -> result.tags().add("Redis"));
        assertEquals(result, new 示例04_记录类与防御性复制.Snapshot(List.of("Java")));
    }
}
