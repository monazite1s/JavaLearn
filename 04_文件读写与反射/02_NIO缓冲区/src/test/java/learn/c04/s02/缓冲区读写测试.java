package learn.c04.s02;

import java.nio.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

// 对照 缓冲区读写.java 的行为。用两个残留字节验证 compact 的作用。
// 可读范围不足四字节时直接 getInt 会下溢。
class 缓冲区读写测试 {
    @Test
    void example() throws Exception {
        assertEquals(-3, 缓冲区读写.encode(-3).getInt());
    }

    @Test
    void boundary() throws Exception {
        var bytes = 缓冲区读写.encode(0);
        bytes.getInt();
        assertThrows(BufferUnderflowException.class, bytes::get);
    }

    @Test
    void compactPreservesPartialInteger() {
        ByteBuffer input = ByteBuffer.allocate(8);
        input.putInt(7).putShort((short) 1).flip();
        assertEquals(7, input.getInt());
        input.compact();
        assertEquals("位置=2 上限=8 容量=8 剩余=6", 缓冲区读写.state(input));
        input.putShort((short) 2).flip();
        assertEquals(65538, input.getInt());
        assertFalse(input.hasRemaining());
    }
}
