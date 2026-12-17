package learn.c00.s00;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class 认识Java测试 {
    // 版本号、供应商、安装路径因机器而异。稳定的断言是 JDK 的模块归属和本项目选择的类路径方式。
    @Test
    void 标准库按职责放在不同模块() {
        assertEquals("java.base", 认识Java.moduleOf(String.class));
        assertEquals("java.sql", 认识Java.moduleOf(java.sql.Connection.class));
    }

    @Test
    void 有Maven坐标也能处于未命名模块() {
        assertEquals("未命名", 认识Java.moduleOf(认识Java.class));
    }
}
