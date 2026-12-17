package learn.c00.s02;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class 读取资源测试 {
    @Test
    void 测试类路径同时包含主资源和测试资源() throws Exception {
        assertEquals("Java 17", 读取资源.read("/课程.txt"));
        assertEquals("仅测试可见", 读取资源.read("/测试输入.txt"));
    }

    @Test
    void 在包目录里找不到位于根目录的文本() {
        // 少一个前导斜杠，查询位置会变为 learn/c00/s02/课程.txt。
        var error = assertThrows(java.io.FileNotFoundException.class, () -> 读取资源.read("课程.txt"));
        assertEquals("课程.txt", error.getMessage());
    }
}
