package learn.c04.s00;

import java.io.IOException;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.util.List;
import static learn.c04.s00.文件读写.*;

// 04.00 / 03　根目录执行 sh 脚本/运行.sh 04 00 03。
// 本节的共用定义在 文件读写.java。按住 Ctrl 或 ⌘ 点击用到的类型可以查看实现。
public class 示例03_换行与空行 {
    public static void main(String[] args) throws IOException {
        // 空文件读出零行。单独一个换行符读出一个空字符串，打印列表时也看起来像 []，因此同时打印行数。
        // CR 加 LF 构成一个行分隔符。连续两个 LF 在甲和乙之间保留一个空行。
        // 03 对比原始内容长度和读出的逻辑行，特别注意单个换行。
        for (String text : List.of("", "\n", "甲\n", "甲\r\n乙", "甲\n\n乙")) {
            List<String> lines = roundTrip(text);
            String visible = text.replace("\r", "<CR>").replace("\n", "<LF>");
            System.out.println("03 [" + visible + "] 行数=" + lines.size() + " 内容=" + lines);
        }
    }
}
