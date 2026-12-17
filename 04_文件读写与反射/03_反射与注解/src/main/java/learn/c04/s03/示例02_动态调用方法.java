package learn.c04.s03;

import java.lang.annotation.*;
import java.lang.reflect.Method;
import java.lang.reflect.InvocationTargetException;
import static learn.c04.s03.注解解析.*;

// 04.03 / 02　根目录执行 sh 脚本/运行.sh 04 03 02。
// 本节的共用定义在 注解解析.java。按住 Ctrl 或 ⌘ 点击用到的类型可以查看实现。
public class 示例02_动态调用方法 {
    public static void main(String[] args) throws ReflectiveOperationException {
        // Method 描述类上的同一个方法。把两个不同的实例传给 invoke 时，
        // 相当于分别在两个对象上调用 summary，方法里的 this 跟着改变。

        // getMethod 根据公开方法名和准确的参数类型定位 summary。
        // 得到的 Method 描述怎样调用这个方法，尚未绑定具体对象。
        // invoke 的第一个参数指定接收者，后面的参数才传给业务方法。换一门课程就会得到另一个标题。
        // 观察直接调用和反射调用结果是否一致。
        // 02 按名称与参数类型定位公开方法，再交给指定对象执行。
        Course first = new Course("Java");
        Course second = new Course("SQL");
        Method method = Course.class.getMethod("summary", int.class);
        System.out.println("02 返回类型=" + method.getReturnType().getSimpleName());
        System.out.println("02 直接调用=" + first.summary(2));
        System.out.println("02 反射调用=" + method.invoke(first, 2));
        System.out.println("02 换个实例=" + card(second, 3));
    }
}
