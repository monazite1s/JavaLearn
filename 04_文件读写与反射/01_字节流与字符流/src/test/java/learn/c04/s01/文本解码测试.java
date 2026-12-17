package learn.c04.s01;

import java.io.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

// 对照 文本解码.java 的行为。同一段输入分别逐块解码和连续解码，检查跨块的“流”能否还原。
class 文本解码测试 {
    @Test
    void example() throws Exception {
        assertArrayEquals(new byte[]{1,2,3,4}, 文本解码.copy(new byte[]{1,2,3,4}));
    }

    @Test
    void boundary() throws Exception {
        assertEquals(0, 文本解码.copy(new byte[0]).length);
    }

    @Test
    void continuousDecodingPreservesMultibyteText() throws Exception {
        String text = "A梨🍐IO流";
        byte[] bytes = text.getBytes(java.nio.charset.StandardCharsets.UTF_8);
        assertEquals(text, 文本解码.decode(文本解码.copy(bytes)));
        assertEquals("", 文本解码.decode(new byte[0]));
        assertArrayEquals(new byte[]{0, -1, 0}, 文本解码.copy(new byte[]{0, -1, 0}));
    }
}
