package learn.c06.s01;

import java.util.*;
import java.lang.ref.*;
import java.lang.management.*;

// 06.01 / 01　根目录执行 sh 脚本/运行.sh 06 01 01。
// 对照主例 类初始化.java，这次只看“类加载器”。
/** 应用类和标准库类由谁定义？ */
public class 示例01_类加载器 {
    public static void main(String[] args) throws Exception {
        // String.class 的加载器可能显示 null，这是引导类加载器在这个 API 中的表示。
        // 应用类通常会显示另一种加载器，不能把 null 解读成 String 尚未加载。

        // String 类由引导加载器加载，其 ClassLoader 为 null。
        // 调用 getClassLoader() 返回 null，故用三元运算符输出引导加载器。
        for (Class<?> type : List.of(String.class, 类初始化.class)) {
            ClassLoader loader = type.getClassLoader();
            // 引导加载器在此 API 中可以用 null 表示。
            String label = loader == null ? "引导加载器" : loader.getClass().getName();
            System.out.println(type.getName() + " -> " + label);
        }
    }
}
