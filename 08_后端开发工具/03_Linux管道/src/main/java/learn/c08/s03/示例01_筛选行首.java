package learn.c08.s03;

import java.util.*;
import java.io.*;

// 08.03 / 01　根目录执行 sh 脚本/运行.sh 08 03 01。
// 对照主例 管道筛选.java，这次只看“筛选行首”。
/** 固定前缀如何排除正文中的关键词？ */
public class 示例01_筛选行首 {
    public static void main(String[] args) throws Exception {
        // ERROR 后的空格划出了级别边界。只测正常样本看不出区别，特意给 ERRORS 和行中出现
        // ERROR 各留一个反例。

        // startsWith 检查开头的 ERROR 与紧随的空格。
        // WARN 正文里出现 ERROR 不能算，ERRORS 也不符合这个级别字段。
        for (String line : List.of("ERROR a", "WARN ERROR x", "ERRORS b")) {
            System.out.printf("包含=%s 行首级别=%s 原文=%s%n",
                line.contains("ERROR"), line.startsWith("ERROR "), line);
        }
    }
}
