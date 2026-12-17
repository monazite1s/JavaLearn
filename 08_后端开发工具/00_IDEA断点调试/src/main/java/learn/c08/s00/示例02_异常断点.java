package learn.c08.s00;

import java.util.*;
import java.io.*;

// 08.00 / 02　根目录执行 sh 脚本/运行.sh 08 00 02。
// 对照主例 断点调试.java，这次只看“异常断点”。
/** 捕获了异常，如何找到最初抛出的位置？ */
public class 示例02_异常断点 {
    public static void main(String[] args) throws Exception {
        // 在 NumberFormatException 的抛出点暂停，即使后面会 catch，
        // 也能看到最初那个 x。只停在循环结束的位置就丢失了这一次调用栈。

        // Integer.parseInt 抛出异常时 catch 捕获并打印跳过信息，
        // 后续正常输入继续执行解析成功语句。
        for (String text : new String[]{"42", "x", "7"}) {
            try {
                // 在 IDEA 添加 NumberFormatException 异常断点，包含已捕获异常。
                int value = Integer.parseInt(text);
                System.out.println("解析成功 " + value);
            } catch (NumberFormatException e) {
                System.out.println("跳过非法输入 " + text);
            }
        }
    }
}
