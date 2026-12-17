package learn.c04.s00;

import java.io.IOException;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.util.List;

// 04.00　Path 指向的文件是否已经存在，哪一步才真正写入磁盘？
// 在项目根目录运行 sh 脚本/运行.sh 04 00。对应断言在 文件读写测试.java。

// 什么时候只是处理名字，什么时候真的访问了磁盘？
// Path 是文件系统里的位置描述。Path.of 和 resolve 能把目录片段拼在一起，
// 即使那份文件还不存在。相对路径要结合进程的工作目录解释，换一个 IDEA 运行配置，源码位置没动，
// 读到的文件却可能不同。先打印绝对路径，再查存在性和权限。
//
// 读回文本还要选择观察单位。readString 保留换行字符，readAllLines
// 返回去掉行尾符的行。甲后一个换行代表一行结束，连续两个换行才会在中间读出额外空行。
// 若需求是精确保留文件原文，不应把按行读取后再拼接当成无损操作。

// Path 表达文件系统里的位置，Files 提供创建、读写、查询与删除等操作。
// 构造路径不要求对应的文件存在。把两者分开，可以在访问磁盘之前先检查最后的文件名、父目录和相对关系。
public class 文件读写 {
    // 磁盘保存字节，程序处理字符串。写入时编码器按字符集规则把文字转成字节，读取时再按相同规则解码。
    // Files.size 衡量字节数，readAllLines 返回去掉行分隔符后的文本列表。
    // 若希望保留原样换行，应读取完整字符串。
    public static void main(String[] args) throws IOException {
        // 想单独看某一步，可以直接运行对应示例的 main。
        示例01_组合路径.main(args);
        示例02_追加与覆盖.main(args);
        示例03_换行与空行.main(args);
    }

    // 写入时决定是否保留旧内容。Files.writeString
    // 不给额外选项时会创建缺失文件或截断已有文件。
    // 这里的 append 只传 APPEND，依赖外部已经建好文件。
    // 若需要首次写也能创建，明确一起给 CREATE。父目录仍需存在。
    // 把字符串长度当成文件大小，会在多字节文字上算错。
    // 另一个常见问题是误以为 APPEND 会自动添加换行，实际换行必须写进追加内容。
    // 本例每份文件都很小，readAllLines 会一次读入整份内容，大文件应逐步读取。
    static void append(Path file, String text) throws IOException {
        // 只允许追加到已有文件。若需兼容新文件，可再传 CREATE。
        Files.writeString(file, text, StandardCharsets.UTF_8, StandardOpenOption.APPEND);
    }

    static List<String> roundTrip(String text) throws IOException {
        Path path = Files.createTempFile("lesson-", ".txt");
        try {
            Files.writeString(path, text, StandardCharsets.UTF_8);
            return Files.readAllLines(path, StandardCharsets.UTF_8);
        } finally {
            Files.deleteIfExists(path);
        }
    }

    // 自测　把“甲、乙”用 LF 和 CRLF 分隔后分别写入。
    // 两份文件都应读出两行，UTF-8 文件大小分别为 7 和 8 字节。用 finally 清理临时文件。
}
