package learn.c10.s00;

import org.springframework.beans.factory.NoUniqueBeanDefinitionException;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// 10.00 / 03　sh 脚本/运行.sh 10 00 03
// 课程目录有两种展示语言。同一个接口有两个 Bean，单靠类型查找就缺了选择依据。
// 这个例子仍是本地方法调用，接口与实现都无须启动 HTTP 服务。
public class 示例03_同类型依赖如何选择 {
    interface Catalog { String title(); }
    record Page(Catalog catalog) {
        String render() { return "《" + catalog.title() + "》"; }
    }

    @Configuration(proxyBeanMethods = false)
    static class Wiring {
        @Bean @Qualifier("zh")
        Catalog chinese() { return () -> "集合"; }

        @Bean @Qualifier("en")
        Catalog english() { return () -> "Collections"; }

        // 容器先按类型找候选，再按限定条件缩小范围。这里选的是 zh 标签，
        // 它和工厂方法名 chinese 不同。Page 本身不需要引用任何框架类型。
        @Bean
        Page page(@Qualifier("zh") Catalog catalog) { return new Page(catalog); }
    }

    static int ambiguousCandidates(AnnotationConfigApplicationContext context) {
        try {
            context.getBean(Catalog.class); // 这里没有限定条件，也没有指定首选实现
            throw new AssertionError("不应静默选择其一");
        } catch (NoUniqueBeanDefinitionException error) {
            return error.getNumberOfBeansFound();
        }
    }

    public static void main(String[] args) {
        try (var context = new AnnotationConfigApplicationContext(Wiring.class)) {
            System.out.println("仅按类型的候选数 " + ambiguousCandidates(context));
            System.out.println("限定后的页面 " + context.getBean(Page.class).render());
        }
        // 练习去掉 page 参数上的限定符。此时错误发生在容器创建 Page 的过程中，
        // 可能还没执行到上面的 println。沿启动异常的 cause 查有哪些候选。
    }
}
