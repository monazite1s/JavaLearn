package learn.c08.s03;

import java.util.*;
import java.io.*;

// 08.03 / 02　根目录执行 sh 脚本/运行.sh 08 03 02。
// 对照主例 管道筛选.java，这次只看“读取行尾”。
/** 末行没有换行符时还能读到吗？ */
public class 示例02_读取行尾 {
    public static void main(String[] args) throws Exception {
        // readLine 会去掉行尾的回车与换行符。
        // 最后的 ERROR last 即使没有结尾换行，也会先作为一行返回，下一次读取才会收到 null。
        // 空行则会产生空字符串，不能把这两种信号当成一回事。

        // 改动对照　把两种换行连在一起，中间就会多打印一对空方括号。
        String text = "ERROR one\r\nINFO two\nERROR last";
        try (var reader = new BufferedReader(new StringReader(text))) {
            int number = 0;
            String line;
            while ((line = reader.readLine()) != null) {
                System.out.println(++number + " [" + line + "]");
            }
        }
    }
}
