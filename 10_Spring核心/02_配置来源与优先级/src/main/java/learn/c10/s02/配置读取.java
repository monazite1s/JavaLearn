package learn.c10.s02;

import org.springframework.context.annotation.*;
import org.springframework.core.env.*;
import java.util.Map;

// 10.02　交换两个属性源的位置，为什么同一个键会得到不同的值？
// 在项目根目录运行 sh 脚本/运行.sh 10 02。对应断言在 配置读取测试.java。

// 配置值从哪来，什么时候变成对象里的数字？
// Environment 可以按顺序查询多份 PropertySource。
// 这里先把 defaults 放到最前，再把 lesson 放到最前。
// 第二次 addFirst 改变了查找顺序，lesson 先被问到。
// 高优先级来源没有这个键才继续往下找，拼错的键和正确的键是两个不同的名字。

@Configuration(proxyBeanMethods = false)
public class 配置读取 {
    record Settings(int size) {}

    @Bean
    Settings settings(Environment env) {
        // getProperty 要求 Integer，来源可以给字符串。
        // 若找到了文本 30，转换后得到整数 30。若所有来源都缺少该键才使用默认值 20。
        // 若已命中却不能转换，错误不会自动变成默认值。查到了负数还要额外做业务范围校验。
        // 找到字符串后，再把它转换为整数。五可以正常转换，负一也可以。这里没有检查分页大小必须为正。
        // 若输入 oops，已经找到了键，只是无法转换，因此不会退回下一张表。
        // 错误发生在创建对象期间，外层会看到 Bean 创建异常。
        return new Settings(env.getProperty("lesson.page.size", Integer.class, 20));
    }

    // 再看 load 的两个重载。一张表时它会补上一张空的基础表。两张表时先创建尚未刷新的上下文，
    // 再取得属性来源集合，把每张 Map 包成带名字的 MapPropertySource。这里要分清两种名字。
    // defaults 和 lesson 便于标识整张表，
    // 真正用来查值的键始终是 lesson.page.size。
    static Settings load(Map<String, Object> values) {
        return load(values, Map.of());
    }

    static Settings load(Map<String, Object> values, Map<String, Object> defaults) {
        try (var context = new AnnotationConfigApplicationContext()) {
            // 在创建 Bean 前准备配置。
            var sources = context.getEnvironment().getPropertySources();

            // 先把基础表放到最前，再把覆盖表也放到最前。第二次 addFirst 会把已有来源往后推，所以覆盖表排第一。
            // 若把这两行调换，基础表就会遮住调试值。
            // 后加入的覆盖层排到首位。缺少某个键时仍可继续向后查找。
            sources.addFirst(new MapPropertySource("defaults", defaults));
            sources.addFirst(new MapPropertySource("lesson", values));

            // register 登记配置类。执行 refresh 时，容器开始实例化普通单例，调用工厂方法。
            // 覆盖表有目标键就取它，没有才向后继续查。即使覆盖表里有许多别的键，也不会阻止读取基础表的分页值。
            context.register(配置读取.class);
            // 先安排属性来源，再 register 配置类，然后 refresh 触发容器创建普通的非懒加载单例。
            // Settings 在工厂方法执行时已捕获一个整数，之后修改原 Map 不会让旧实例自动重算。
            // 这里是手工组合的 Spring Environment，不可直接当成完整 Spring Boot
            // 的默认优先级表。
            context.refresh();
            return context.getBean(Settings.class);
        }
    }

    public static void main(String[] args) throws Exception {
        String key = "lesson.page.size";
        Map<String, Object> defaults = Map.of(key, "12");
        System.out.println("实验 未传配置=" + load(Map.of()).size());
        System.out.println("实验 仅基础层=" + load(Map.of(), defaults).size());
        System.out.println("实验 覆盖层优先=" + load(Map.of(key, "5"), defaults).size());

        // 字符串能转换成整数，并不保证它能当作分页大小。
        System.out.println("实验 可转换的负值=" + load(Map.of(key, "-1")).size());
        try {
            load(Map.of(key, "oops"), defaults);
        } catch (org.springframework.beans.BeansException error) {
            System.out.println("实验 转换失败=" + error.getMostSpecificCause().getClass().getSimpleName());
        }
    }

    // 自测　在覆盖表只放一个拼错的键 lesson.page.szie，基础表仍为十二。
    // 结果应为 12，改正后应变成 5。
}
