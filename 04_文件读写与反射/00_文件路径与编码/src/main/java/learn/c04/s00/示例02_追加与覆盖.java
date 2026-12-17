package learn.c04.s00;

import java.io.IOException;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.util.List;
import static learn.c04.s00.文件读写.*;

// 04.00 / 02　根目录执行 sh 脚本/运行.sh 04 00 02。
// 本节的共用定义在 文件读写.java。按住 Ctrl 或 ⌘ 点击用到的类型可以查看实现。
public class 示例02_追加与覆盖 {
    public static void main(String[] args) throws IOException {
        // createTempFile 已经创建了文件。
        // 写入苹果得到 6 字节，追加一个 LF 与梨再增加 4 字节。
        // 第二次不传选项调用 writeString 会截断原内容，所以最后只剩茶。
        // 把断点放在 finally 内部，可以检查删除前后的差别。
        // 02 用随机临时文件隔离写入，避免触碰已有文件。
        Path file = Files.createTempFile("fruit-", ".txt");
        try {
            Files.writeString(file, "苹果", StandardCharsets.UTF_8);
            System.out.println("02 初次写入=" + Files.size(file) + "字节");
            append(file, "\n梨");
            System.out.println("02 追加后=" + Files.size(file) + "字节 " + Files.readAllLines(file));
            Files.writeString(file, "茶", StandardCharsets.UTF_8);
            System.out.println("02 覆盖后=" + Files.readString(file));
        } finally {
            Files.deleteIfExists(file);
        }
        System.out.println("02 清理后存在=" + Files.exists(file));
    }
}
