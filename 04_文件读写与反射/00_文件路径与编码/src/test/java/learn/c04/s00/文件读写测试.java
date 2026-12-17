package learn.c04.s00;

import java.nio.file.*;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

// 对照 文件读写.java 的行为。分别验证追加与覆盖后的内容，并区分一个空行和一个空文件。
class 文件读写测试 {
    @Test
    void example() throws Exception {
        assertEquals(List.of("甲", "乙"), 文件读写.roundTrip("甲\r\n乙"));
    }

    @Test
    void boundary() throws Exception {
        assertTrue(文件读写.roundTrip("").isEmpty());
    }

    @Test
    void appendKeepsPreviousBytesAndBlankLines() throws Exception {
        Path file = Files.createTempFile("lesson-test-", ".txt");
        try {
            Files.writeString(file, "甲");
            文件读写.append(file, "\n\n乙");
            assertEquals(8L, Files.size(file));
            assertEquals(List.of("甲", "", "乙"), Files.readAllLines(file));
            assertEquals(List.of(""), 文件读写.roundTrip("\n"));
        } finally {
            Files.deleteIfExists(file);
        }
    }
}
