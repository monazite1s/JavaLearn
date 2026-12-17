package learn.c08.s04;

import java.util.*;
import java.io.*;

// 08.04 / 02　根目录执行 sh 脚本/运行.sh 08 04 02。
// 对照主例 容器配置.java，这次只看“核对运行环境”。
/** 容器内外的运行时和入口路径有什么区别？ */
public class 示例02_核对运行环境 {
    public static void main(String[] args) throws Exception {
        // 对照 java.version、user.dir 与实际加载类的位置。宿主机运行打印的是宿主机上的信息。
        // 只有运行容器中的 Java 进程，才能据此判断镜像里的环境。
        // 启动容器时可用 --entrypoint java 改为执行本类。
        System.out.println("运行时 " + System.getProperty("java.version"));
        System.out.println("当前目录 " + System.getProperty("user.dir"));
        System.out.println("主类路径 " + 容器配置.classLocation());
        System.out.println("入口资源存在 " + (容器配置.class.getResource("容器配置.class") != null));
    }
}
