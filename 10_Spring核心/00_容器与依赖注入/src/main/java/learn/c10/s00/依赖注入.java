package learn.c10.s00;

import org.springframework.context.annotation.*;

// 10.00　手工传入对象就能实现依赖注入，交给 Spring 之后谁负责选对象？
// 在项目根目录运行 sh 脚本/运行.sh 10 00。对应断言在 依赖注入测试.java。

// Spring 怎样知道 checkout 需要传入什么？
// 先看手工版本。Checkout 的构造参数类型是 Price，调用方传入一个实现。
// Price 只有一个抽象方法，因此 () -> 10 就能成为实现。
// 换成返回 8 的对象，计算三件的结果从 30 变成 24，Checkout
// 不需要知道外面如何挑选单价。
//
// @Configuration 告诉容器这里有装配规则。@Bean 方法描述如何生产一个对象。
// 容器准备调用 checkout(Price price) 时，从已登记的定义寻找合适的 Price，
// 获得它的实例后才调用工厂方法。方法中的 new Checkout(price) 依旧是普通 Java
// 构造，只是参数由容器提供。
//
// proxyBeanMethods=false 时直接调用 price() 是一次普通方法调用，
// 不能用它向容器索要已管理的实例。通过工厂方法参数注入能明确复用容器选出的依赖。
// 默认单例的范围是每个容器里的同一份 Bean 定义，另开容器可以有其他实例。
// 共享服务里不要把每次请求的临时数据存为成员变量。

@Configuration(proxyBeanMethods = false)
public class 依赖注入 {
    // 结账只依赖单价这个能力，不关心价格来自配置还是促销规则。
    interface Price {
        int unit();
    }

    record Checkout(Price price) {
        int total(int quantity) {
            if (quantity < 0) throw new IllegalArgumentException("negative quantity");
            // 整数超出范围时报告错误，避免返回错误金额。
            return Math.multiplyExact(quantity, price.unit());
        }
    }

    @Bean
    Price price() { return () -> 10; }

    // 创建 checkout 时，容器发现方法参数要求一个 Price。
    // 这里恰好只有一份匹配的定义，容器会取得对应实例，再把它传给工厂方法。方法体依旧执行普通构造器。
    // 谁负责组织对象之间的创建和调用关系，这里体现了控制反转。
    // 方法参数由容器按类型解析。
    @Bean
    Checkout checkout(Price price) { return new Checkout(price); }

    // 接着运行同包的示例03 让两种同类型实现共存，看看容器怎样选择中文目录。
    // 项目根目录执行 sh 脚本/运行.sh 10 00 03。
    public static void main(String[] args) throws Exception {
        // 在 main 的前两行，调用者创建了两个收银对象。
        // 把 sale.total(3) 展开，先判断数量非负，再向传入的对象取到八，最后做整数乘法得到二十四。
        // 把协作者从外部交给使用它的对象，这就是依赖注入。
        // 此时没有启动任何框架，所以算错金额时可以直接在这里定位问题。
        // 先不用框架。换掉依赖，保留同一段结账算法。
        var standard = new Checkout(() -> 10);
        var sale = new Checkout(() -> 8);
        System.out.printf("实验 手工装配 3 件：原价=%d，优惠价=%d%n", standard.total(3), sale.total(3));

        // 构造 AnnotationConfigApplicationContext 并传入配置类，
        // Spring 读取两个带 @Bean 的方法，得到对象的创建方式。由容器管理的这些对象叫作 Bean。
        try (var context = new AnnotationConfigApplicationContext(依赖注入.class)) {
            // 入口通过类型取得结账对象，调用 total 时无需知道定价对象从何而来。
            // 默认作用域内，同一个容器重复取得同一份定义会返回相同实例。重新创建容器就没有这个保证。
            // 取出对象后，调用者只需提供数量。
            var checkout = context.getBean(Checkout.class);
            var unitPrice = context.getBean(Price.class);
            System.out.printf("实验 容器装配 单价=%d，3 件=%d，0 件=%d%n",
                unitPrice.unit(), checkout.total(3), checkout.total(0));
            System.out.println("实验 注入与查到的单价对象相同=" + (checkout.price() == unitPrice));
            System.out.println("实验 第二次查到同一个结账对象=" + (checkout == context.getBean(Checkout.class)));
        }
    }

    // 自测　不启动容器，给单价为七的定价方式写测试。购买四件得到 28，负数仍触发参数异常。
}
