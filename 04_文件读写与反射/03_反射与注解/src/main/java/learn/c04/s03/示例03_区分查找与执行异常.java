package learn.c04.s03;

import java.lang.annotation.*;
import java.lang.reflect.Method;
import java.lang.reflect.InvocationTargetException;
import static learn.c04.s03.注解解析.*;

// 04.03 / 03　根目录执行 sh 脚本/运行.sh 04 03 03。
// 本节的共用定义在 注解解析.java。按住 Ctrl 或 ⌘ 点击用到的类型可以查看实现。
public class 示例03_区分查找与执行异常 {
    public static void main(String[] args) throws ReflectiveOperationException {
        // 查找时写成 Integer.class，无法匹配声明为 int 的参数，
        // 抛出 NoSuchMethodException。传入负课时时方法已经找到，进入业务代码后才抛出异常。
        // 反射层将其包装为 InvocationTargetException，
        // 使用 getCause 获取具体原因。
        // 03 找不到方法，与找到后业务代码失败，是两个不同阶段。
        try {
            Course.class.getMethod("summary", Integer.class);
        } catch (NoSuchMethodException e) {
            System.out.println("03 查找阶段=" + e.getClass().getSimpleName());
        }
        try {
            card(new Course("Java"), -1);
        } catch (InvocationTargetException e) {
            System.out.println("03 执行阶段=" + e.getClass().getSimpleName());
            System.out.println("03 原因=" + e.getCause().getMessage());
        }
    }
}
