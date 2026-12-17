package learn.c04.s01;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import static learn.c04.s01.文本解码.*;

// 04.01 / 01　根目录执行 sh 脚本/运行.sh 04 01 01。
// 本节的共用定义在 文本解码.java。按住 Ctrl 或 ⌘ 点击用到的类型可以查看实现。
public class 示例01_字符与字节 {
    public static void main(String[] args) throws IOException {
        // String.length 统计 UTF-16 码元，getBytes 得到指定编码的字节。
        // 梨子表情占两个码元、四个 UTF-8 字节。处理请求体长度时要用发送的字节数。

        // Java 的 String.length 统计 UTF-16 代码单元。
        // 普通英文字母通常占一个单元和一个 UTF-8 字节。流占一个单元和三个 UTF-8 字节。
        // 梨的表情占两个单元和四个字节。可见字符串长度、字节数和眼睛看到的符号数量可能都不同。
        // 01 对比字符串长度与编码后字节数。
        for (String text : new String[]{"IO", "流", "IO流", "🍐"}) {
            byte[] data = text.getBytes(StandardCharsets.UTF_8);
            System.out.println("01 " + text + " UTF-16单元=" + text.length()
                    + " UTF-8字节=" + data.length);
        }
    }
}
