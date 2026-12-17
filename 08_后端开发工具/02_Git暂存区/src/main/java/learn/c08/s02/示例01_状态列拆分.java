package learn.c08.s02;

import java.util.*;
import java.io.*;

// 08.02 / 01　根目录执行 sh 脚本/运行.sh 08 02 01。
// 对照主例 暂存区分析.java，这次只看“状态列拆分”。
/** 为什么不能对短格式整行去空格？ */
public class 示例01_状态列拆分 {
    public static void main(String[] args) throws Exception {
        // 比较两条只差空格位置的输入。第一列与第二列是在回答两个不同的问题，按空白 split
        // 会把这条证据抹掉。

        // 第一列是暂存状态，第二列是工作区状态。空格占一列。先 strip 会把第二列的 M 移到第一列，造成误判。
        for (String line : List.of(" M note.txt", "M  note.txt")) {
            System.out.printf("暂存列 [%c] 工作区列 [%c]%n", line.charAt(0), line.charAt(1));
            System.out.println("原记录 " + 暂存区分析.state(line));
            System.out.println("去空格后 " + 暂存区分析.state(line.strip()));
        }
    }
}
