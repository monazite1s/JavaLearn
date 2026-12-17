package learn.c06.s01;

import java.util.*;
import java.lang.ref.*;
import java.lang.management.*;

// 06.01 / 02　根目录执行 sh 脚本/运行.sh 06 01 02。
// 对照主例 类初始化.java，这次只看“嵌套类名称”。
/** 为什么照抄源文件里的类型名查找会失败？ */
public class 示例02_嵌套类名称 {
    public static void main(String[] args) throws Exception {
        // 同一个嵌套类可以有几种写法。源码中用外部类名点 Target 便于阅读，Class.forName
        // 却接收二进制名。对照两行输出，包名里的点仍保留，只把这里的嵌套分隔看成美元符号。

        // 包名仍用点分隔，区别在外部类和内部类之间。
        // Class.forName 需要二进制名，使用 类初始化$Target，规范名里这处是点。
        Class<?> type = 类初始化.Target.class;
        System.out.println("规范名 " + type.getCanonicalName());
        System.out.println("二进制名 " + type.getName());
        try {
            Class.forName(type.getCanonicalName());
        } catch (ClassNotFoundException expected) {
            System.out.println("无法用带点的嵌套类规范名定位");
        }
        System.out.println("二进制名命中 " + (Class.forName(type.getName()) == type));
    }
}
