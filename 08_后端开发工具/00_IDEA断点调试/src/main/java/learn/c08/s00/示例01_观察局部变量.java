package learn.c08.s00;

import java.util.*;
import java.io.*;

// 08.00 / 01　根目录执行 sh 脚本/运行.sh 08 00 01。
// 对照主例 断点调试.java，这次只看“观察局部变量”。
/** 第三次进入循环体时前一轮累计值是多少？ */
public class 示例01_观察局部变量 {
    public static void main(String[] args) throws Exception {
        // 第三轮先暂停在累加语句之前，观察 i=3、total=3。
        // 单步执行后 total=6，previous 仍为 3。
        // 断点停在不同位置会给出不同读数，调试时先标明取样在写入前还是写入后。

        // total 从 0 开始，每轮用 previous 留下旧值。
        // 第三轮停在累加前，应看到 i 为 3、total 为 3。单步执行后总和变为 6。
        int total = 0;
        for (int i = 1; i <= 4; i++) {
            int previous = total;
            total += i; // 设置条件断点 i == 3，比较执行前后
            System.out.printf("第 %d 轮 %d + %d = %d%n", i, previous, i, total);
        }
    }
}
