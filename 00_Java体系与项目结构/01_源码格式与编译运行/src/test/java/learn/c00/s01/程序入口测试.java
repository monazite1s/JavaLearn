package learn.c00.s01;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class 程序入口测试 {
    // 测试目录与主目录不同，但包名相同。这就是 package 限制访问范围的一次实际应用。
    @Test
    void 每个实例保留自己的前缀() {
        var first = new 程序入口("你好");
        var second = new 程序入口("欢迎");
        assertEquals("你好，Java", first.greet("Java"));
        assertEquals("欢迎，Java", second.greet("Java"));
    }

    @Test
    void 不同调用有各自的参数() {
        var app = new 程序入口("你好");
        assertEquals("你好，TypeScript", app.greet("TypeScript"));
        assertEquals("你好，Java", app.greet("Java"));
    }
}
