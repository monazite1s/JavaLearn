package learn.c08.s03;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

// 对照 管道筛选.java 的行为。同时输入 CRLF 和没有换行符的末行，检查按行读取是否丢记录。
class 管道筛选测试 {
    @Test
    void example() throws Exception {
        assertEquals(1L, 管道筛选.errors(java.util.stream.Stream.of("ERROR x", "INFO ERROR y")));
    }

    @Test
    void boundary() throws Exception {
        assertEquals(0L, 管道筛选.errors(java.util.stream.Stream.empty()));
    }

    @Test
    void pipeHandlesCrLfAndUnterminatedLastLine() {
        byte[] data = "ERROR x\r\nINFO ERROR\r\nERROR y".getBytes(java.nio.charset.StandardCharsets.UTF_8);
        assertEquals(2, 管道筛选.countInput(new java.io.ByteArrayInputStream(data)));
        assertFalse(管道筛选.isError("ERRORS x"));
        assertFalse(管道筛选.isError(" ERROR x"));
    }
}
