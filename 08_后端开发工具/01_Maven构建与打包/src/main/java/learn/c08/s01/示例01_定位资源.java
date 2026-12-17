package learn.c08.s01;

import java.util.*;
import java.io.*;

// 08.01 / 01　根目录执行 sh 脚本/运行.sh 08 01 01。
// 对照主例 字节码定位.java，这次只看“定位资源”。
/** 主代码输出目录包含测试类吗？ */
public class 示例01_定位资源 {
    public static void main(String[] args) throws Exception {
        // getResource 按运行时类路径查找。
        // 对照 target/classes 与 target/test-classes 的路径，
        // 留意正常启动和启动测试时可见的资源范围不同。
        ClassLoader loader = 字节码定位.class.getClassLoader();
        String main = "learn/c08/s01/字节码定位.class";
        String test = "learn/c08/s01/字节码定位测试.class";
        // 用运行时类路径观察，IDE 如果包含测试输出，结果可能不同。
        System.out.println("主类 " + loader.getResource(main));
        System.out.println("测试类 " + loader.getResource(test));
    }
}
