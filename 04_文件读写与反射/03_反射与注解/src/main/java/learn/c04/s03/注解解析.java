package learn.c04.s03;

import java.lang.annotation.*;
import java.lang.reflect.Method;
import java.lang.reflect.InvocationTargetException;

// 04.03　怎样借助注解给类型起别名，怎样在不同对象上调用同一个方法？
// 在项目根目录运行 sh 脚本/运行.sh 04 03。对应断言在 注解解析测试.java。

// 注解写在类上，谁让它真正生效？
// 对象保存实例数据，Class 对象描述这个类型本身。
// course.getClass() 从对象拿实际类型，Course.class 直接写出已知类型。
// Class<?> 表示某个尚未确定的类型描述。反射让程序在运行阶段再查询声明、挑选方法并发起调用。
//
// 先用 getMethod 按公开方法名和形参类型精确查找。
// summary(int) 和 summary(Integer) 是不同签名，查找阶段不自动装箱补救。
// 再用 invoke 指定接收对象和实参。若方法内自己抛异常，调用者会拿到
// InvocationTargetException，需要解开 cause 看业务根因。
// 查找失败时方法体根本没运行。

// 反射允许程序在运行时检查类型、查找成员并调用方法。Course.class 是通过类名得到的类型描述，
// course.getClass() 从具体对象取得实际类型。
// 两个 Course 对象可以保存不同的标题，却共用同一个类型描述。
public class 注解解析 {
    public static void main(String[] args) throws ReflectiveOperationException {
        // 想单独看某一步，可以直接运行对应示例的 main。
        示例01_读取类型注解.main(args);
        示例02_动态调用方法.main(args);
        示例03_区分查找与执行异常.main(args);
    }

    // Label 的 Target 把使用位置限制在类型声明上，Retention(RUNTIME)
    // 使运行时的反射代码能读取它。只写注解不会自动执行任何逻辑，必须有代码去获取它并根据值作决定。
    // 若保留策略只是 CLASS，编译产物可以有注解，运行时反射却读不到。
    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.TYPE)
    @interface Label {
        String value();
    }

    @Label("课程")
    static class Course {
        private final String title;

        Course() { this("入门"); }

        Course(String title) {
            this.title = title;
        }

        public String summary(int lessons) {
            if (lessons < 0) throw new IllegalArgumentException("课时不能为负");
            return title + " 共" + lessons + "节";
        }
    }

    // 注解给程序元素附加元数据。
    // @Target(ElementType.TYPE) 限定 Label 的标注位置，
    // @Retention(RetentionPolicy.RUNTIME) 让运行时反射可以读取它。
    // 注解本身不会自动修改页面标题，真正使用标注的是 name 方法。
    // 理解这种分工，有助于以后阅读框架的注解配置。
    static String name(Class<?> type) {
        Label label = type.getAnnotation(Label.class);
        return label == null ? type.getSimpleName() : label.value();
    }

    // 不要以为普通调用能自动拆箱，反射查找也会代替你选择重载。查找依赖声明签名。
    // 另一个错误是直接对缺失注解调用 value，导致空指针。
    // 类和方法在编译时已确定时，直接调用通常更清晰，也能提前发现拼写错误。
    static String card(Course course, int lessons) throws ReflectiveOperationException {
        Class<?> type = course.getClass();
        Method summary = type.getMethod("summary", int.class);
        return name(type) + " " + summary.invoke(course, lessons);
    }

    // 自测　创建一个标注为“讲师”的 Teacher 类，先验证 name 返回讲师，再移除注解，
    // 确认回退为 Teacher。
}
