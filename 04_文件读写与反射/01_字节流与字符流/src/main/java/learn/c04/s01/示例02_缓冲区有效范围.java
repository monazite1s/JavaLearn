package learn.c04.s01;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import static learn.c04.s01.文本解码.*;

// 04.01 / 02　根目录执行 sh 脚本/运行.sh 04 01 02。
// 本节的共用定义在 文本解码.java。按住 Ctrl 或 ⌘ 点击用到的类型可以查看实现。
public class 示例02_缓冲区有效范围 {
    public static void main(String[] args) throws IOException {
        // IO流编码后有 5 个字节，缓冲区长度为 3。第二次只读到两个字节，数组最后一个位置还保留旧值。
        // 若每轮都写完整数组，会得到 6 个字节。打印出的负数来自 Java 的有符号 byte，不代表文件损坏。
        // 02 同一个缓冲区被重复使用，第二批末尾仍有上一批的旧数据。
        byte[] source = "IO流".getBytes(StandardCharsets.UTF_8);
        try (var in = new ByteArrayInputStream(source)) {
            byte[] buffer = new byte[3];
            int n;
            while ((n = in.read(buffer)) != -1) {
                System.out.println("02 有效=" + n + " 缓冲区=" + Arrays.toString(buffer));
            }
            System.out.println("02 再读=" + in.read(buffer));
        }
        byte[] restored = copy(source);
        System.out.println("02 完整复制=" + Arrays.equals(source, restored));
    }
}
