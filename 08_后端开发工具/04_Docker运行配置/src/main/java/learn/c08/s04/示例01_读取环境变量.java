package learn.c08.s04;

import java.util.*;
import java.io.*;

// 08.04 / 01　根目录执行 sh 脚本/运行.sh 08 04 01。
// 对照主例 容器配置.java，这次只看“读取环境变量”。
/** 当前进程是否收到了指定变量？ */
public class 示例01_读取环境变量 {
    public static void main(String[] args) throws Exception {
        // System.getenv 读取当前进程继承的环境。
        // 在另一个终端刚设置的值，不会回写到已经启动的 Java 进程。

        // System.getenv 查询不存在的键会返回 null。
        // 变量即使存在也可能全是空白，所以先检查有无，再检查是否可用，最后看程序采用的默认值。
        String name = System.getenv("LESSON_NAME");
        System.out.println("存在变量 " + (name != null));
        System.out.println("非空配置 " + (name != null && !name.isBlank()));
        System.out.println("应用采用 " + 容器配置.greeting(name));
    }
}
