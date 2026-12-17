package learn.c04.s01;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import static learn.c04.s01.文本解码.*;

// 04.01 / 03　根目录执行 sh 脚本/运行.sh 04 01 03。
// 本节的共用定义在 文本解码.java。按住 Ctrl 或 ⌘ 点击用到的类型可以查看实现。
public class 示例03_连续解码 {
    public static void main(String[] args) throws IOException {
        // 把五个字节画成 49 4F E6 | B5 81。竖线是读取边界，E6 后面还需要两字节。
        // 把第一次残缺的字符换成替代符之后，简单拼接两个字符串也救不回原文。

        // 第一段末尾只留下流的第一个字节。两段各自创建 String，任何一段都看不到完整汉字。
        // 连续使用同一个 InputStreamReader 才能让解码器维护读取状态。
        // try 括号中的资源会在离开代码块时自动关闭。
        // 03 强行按字节分段解码对比连续解码。
        byte[] bytes = "IO流".getBytes(StandardCharsets.UTF_8);
        String left = new String(bytes, 0, 3, StandardCharsets.UTF_8);
        String right = new String(bytes, 3, 2, StandardCharsets.UTF_8);
        System.out.println("03 分段解码正确=" + (left + right).equals("IO流"));
        System.out.println("03 连续解码=" + decode(bytes));
    }
}
