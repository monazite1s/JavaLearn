package learn.c08.s01;

import java.util.*;
import java.io.*;

// 08.01 / 02　根目录执行 sh 脚本/运行.sh 08 01 02。
// 对照主例 字节码定位.java，这次只看“读取字节码版本”。
/** 编译器的目标版本如何在产物中体现？ */
public class 示例02_读取字节码版本 {
    public static void main(String[] args) throws Exception {
        // 文件头后跟次版本和主版本两个无符号短整数。按 Java 17 目标编译时主版本是 61，
        // 读取它比只看当前 java -version 更能说明这个文件的编译目标。

        // 文件头前四字节是 CAFEBABE，接下来两个字节是次版本，再两个字节是主版本。
        // 读出主版本 61 表明这份字节码目标是 Java 17。
        try (var in = new DataInputStream(字节码定位.class.getResourceAsStream("字节码定位.class"))) {
            int header = in.readInt();
            int minor = in.readUnsignedShort();
            int major = in.readUnsignedShort();
            System.out.printf("文件头 %x 主版本 %d 次版本 %d%n", header, major, minor);
            System.out.println("Java 17 字节码 " + (major == 61));
        }
    }
}
