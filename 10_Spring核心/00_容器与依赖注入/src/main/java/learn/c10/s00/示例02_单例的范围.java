package learn.c10.s00;

import org.springframework.context.annotation.AnnotationConfigApplicationContext;

// 10.00 / 02　根目录执行 sh 脚本/运行.sh 10 00 02。
// 对照主例 依赖注入.java，这次只看“单例的范围”。
public class 示例02_单例的范围 {
    public static void main(String[] args) throws Exception {
        // 同一容器里，按名称和按类型都落到 checkout 这份定义。换另一个容器后有一套独立的定义和实例。
        // 两边计算三件都得到 30，只能证明这次行为相同，不能证明它们是同一个对象。

        // 同一容器按名称和按类型找到同一份 Bean 定义，因此返回同一个对象。
        // 不同容器各自创建实例，使用相同规则时算出的结果仍然可以相等。
        // 用两个容器检验单例对象的共享边界。
        try (var first = new AnnotationConfigApplicationContext(依赖注入.class);
             var second = new AnnotationConfigApplicationContext(依赖注入.class)) {
            var checkout = first.getBean(依赖注入.Checkout.class);
            var same = first.getBean("checkout", 依赖注入.Checkout.class);
            var other = second.getBean(依赖注入.Checkout.class);
            System.out.println("同一容器按名和按类型取出相同实例=" + (checkout == same));
            System.out.println("跨容器共享实例=" + (checkout == other));
            System.out.println("不同实例计算结果相同=" + (checkout.total(3) == other.total(3)));
        }
    }
}
