package learn.c04.s03;

import java.lang.annotation.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

// 对照 注解解析.java 的行为。
// 查找时传错签名和被调用的方法拒绝负数是两条异常路径，后者要打开 cause。
class 注解解析测试 {
    @Test
    void example() throws Exception {
        assertEquals("课程", 注解解析.name(注解解析.Course.class));
    }

    @Test
    void boundary() throws Exception {
        assertEquals("Integer", 注解解析.name(Integer.class));
    }

    @Test
    void reflectionUsesReceiverAndRetainsOriginalError() throws Exception {
        注解解析.Course sql = new 注解解析.Course("SQL");
        assertEquals("课程 SQL 共3节", 注解解析.card(sql, 3));
        assertThrows(NoSuchMethodException.class, () -> 注解解析.Course.class.getMethod("summary", Integer.class));
        var error = assertThrows(java.lang.reflect.InvocationTargetException.class, () -> 注解解析.card(sql, -1));
        assertInstanceOf(IllegalArgumentException.class, error.getCause());
        assertEquals("课时不能为负", error.getCause().getMessage());
    }
}
