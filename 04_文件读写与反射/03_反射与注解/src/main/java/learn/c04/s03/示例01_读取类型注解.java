package learn.c04.s03;

import java.lang.annotation.*;
import java.lang.reflect.Method;
import java.lang.reflect.InvocationTargetException;
import static learn.c04.s03.注解解析.*;

// 04.03 / 01　根目录执行 sh 脚本/运行.sh 04 03 01。
// 本节的共用定义在 注解解析.java。按住 Ctrl 或 ⌘ 点击用到的类型可以查看实现。
public class 示例01_读取类型注解 {
    public static void main(String[] args) throws ReflectiveOperationException {
        // 先看 Label 的声明和 Course 上的使用位置，再进入 name。
        // getAnnotation 找到标签时读取 value。
        // String 与 Integer 没有这个标注，会走默认分支，显示简单类名。
        // 01 对比从类型字面量和已有对象获得的描述。
        Course course = new Course("Java");
        Class<?> type = course.getClass();
        System.out.println("01 同一类型=" + (type == Course.class));
        for (Class<?> candidate : new Class<?>[]{type, String.class, Integer.class}) {
            System.out.println("01 " + candidate.getSimpleName() + " -> " + name(candidate));
        }
    }
}
