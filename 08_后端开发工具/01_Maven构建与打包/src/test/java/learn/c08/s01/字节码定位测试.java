package learn.c08.s01;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

// 对照 字节码定位.java 的行为。
// 从 class 文件读取开头四字节并与魔数比较，核对找到的确实是字节码。
class 字节码定位测试 {
    @Test
    void example() throws Exception {
        assertEquals("learn/c08/s01/字节码定位.class", 字节码定位.entry(字节码定位.class));
    }

    @Test
    void boundary() throws Exception {
        assertEquals("java/lang/String.class", 字节码定位.entry(String.class));
    }

    @Test
    void compiledClassHasExpectedMagic() throws Exception {
        var source = 字节码定位.locate(字节码定位.class);
        assertTrue(source.toURI().getPath().endsWith(字节码定位.entry(字节码定位.class)));
        assertEquals("cafebabe", 字节码定位.magic(source));
    }
}
