# IoC 与依赖注入

> 源码导读 · [本章导航](../README.md) · [整条路线](../../README.md)

先打开 [依赖注入.java](src/main/java/learn/c10/s00/依赖注入.java)，再对照 [依赖注入测试.java](src/test/java/learn/c10/s00/依赖注入测试.java)。在项目根目录执行 `sh 脚本/运行.sh 10 00`。

前置知识包括接口、lambda、构造器和对象引用。假设你写了一个收银程序，平日每件十元，促销日八元。买三件的乘法没有变，变化的只是单价。如果把数字十写死在 total 中，每换一次价格就得修改计算过程。如何把定价规则从结账流程中拿出来？

## Spring 怎样知道 checkout 需要传入什么？

先看手工版本。Checkout 的构造参数类型是 Price，调用方传入一个实现。Price 只有一个抽象方法，因此 () -> 10 就能成为实现。换成返回 8 的对象，计算三件的结果从 30 变成 24，Checkout 不需要知道外面如何挑选单价。

@Configuration 告诉容器这里有装配规则。@Bean 方法描述如何生产一个对象。容器准备调用 checkout(Price price) 时，从已登记的定义寻找合适的 Price，获得它的实例后才调用工厂方法。方法中的 new Checkout(price) 依旧是普通 Java 构造，只是参数由容器提供。

proxyBeanMethods=false 时直接调用 price() 是一次普通方法调用，不能用它向容器索要已管理的实例。通过工厂方法参数注入能明确复用容器选出的依赖。默认单例的范围是每个容器里的同一份 Bean 定义，另开容器可以有其他实例。共享服务里不要把每次请求的临时数据存为成员变量。

## 分步运行编号源码

用 IDE 打开根 Maven 工程，按顺序点击下列文件中 main 旁的运行按钮。也可在根目录逐条执行对应命令，最后再运行综合案例。

1. [示例01_构造器注入.java](src/main/java/learn/c10/s00/示例01_构造器注入.java)　固定购物数量，让三种价格策略复用同一段乘法。
2. [示例02_单例的范围.java](src/main/java/learn/c10/s00/示例02_单例的范围.java)　用两个容器检验单例对象的共享边界。

```sh
mvn -pl 10_Spring核心/00_容器与依赖注入 compile exec:exec -Dlesson.main=learn.c10.s00.示例01_构造器注入
mvn -pl 10_Spring核心/00_容器与依赖注入 compile exec:exec -Dlesson.main=learn.c10.s00.示例02_单例的范围
```

## 第一次装配，用普通 Java 找到依赖

打开 [依赖注入.java](src/main/java/learn/c10/s00/依赖注入.java)，先遮住所有带注解的方法，只读 Price 和 Checkout。Price 只有一个抽象方法 unit，所以 `() -> 8` 就可以提供这个接口的实现。Checkout 是一个记录类，构造器接收 Price，并生成访问器 price()。注意两个相似的名字，checkout.price() 取出定价对象，再调用 unit() 才会得到数字。

在 main 的前两行，调用者创建了两个收银对象。把 sale.total(3) 展开，先判断数量非负，再向传入的对象取到八，最后做整数乘法得到二十四。把协作者从外部交给使用它的对象，这就是依赖注入。此时没有启动任何框架，所以算错金额时可以直接在这里定位问题。

## 第二次装配，把创建工作交给容器

1. 构造 AnnotationConfigApplicationContext 并传入配置类，Spring 读取两个带 @Bean 的方法，得到对象的创建方式。由容器管理的这些对象叫作 Bean。
2. 创建 checkout 时，容器发现方法参数要求一个 Price。这里恰好只有一份匹配的定义，容器会取得对应实例，再把它传给工厂方法。方法体依旧执行普通构造器。谁负责组织对象之间的创建和调用关系，这里体现了控制反转。
3. 入口通过类型取得结账对象，调用 total 时无需知道定价对象从何而来。默认作用域内，同一个容器重复取得同一份定义会返回相同实例。重新创建容器就没有这个保证。

## 运行与预期结果

在 java-learning 根目录使用 JDK 17 和 Maven 执行

```sh
mvn -pl 10_Spring核心/00_容器与依赖注入 test exec:exec
```

先找手工装配的 30 和 24，再看容器返回的单价 10、总额 30 和空购物车的 0。最后两个引用比较均为 true。[依赖注入测试.java](src/test/java/learn/c10/s00/依赖注入测试.java) 用 assertSame 核对身份，因为两个不同对象也可能算出同一个金额。常见误区是直接调用配置类的方法，误以为一定能取到容器实例。本例关闭了配置方法代理，直接调用 checkout 会执行一次新的构造。

## 继续实验　同类型依赖如何选择

[示例03_同类型依赖如何选择.java](src/main/java/learn/c10/s00/示例03_同类型依赖如何选择.java) · [同类型依赖如何选择测试.java](src/test/java/learn/c10/s00/同类型依赖如何选择测试.java)

从项目根目录运行 `sh 脚本/运行.sh 10 00 03`。

两种 Catalog 都已注册，直接按类型取一个会遇到两个候选。创建 Page 时限定为 zh，得到《集合》。把限定符改成 en 会得到《Collections》。若决定让多数注入点默认使用某一实现，可研究 @Primary。限定符表达的是本次注入要哪组候选。

[Spring 限定符](https://docs.spring.io/spring-framework/reference/core/beans/annotation-config/autowired-qualifiers.html)

## 练习与验收

1. 不启动容器，给单价为七的定价方式写测试。购买四件得到 28，负数仍触发参数异常。
2. 新增一个名为 salePrice 的 Bean，先观察同类型候选增加后容器无法唯一选择，再在优惠定义上加 @Primary。三件应付 24，原来的手工装配测试仍然通过。

[官方参考 · IoC 与依赖注入](https://docs.spring.io/spring-framework/reference/core/beans/dependencies/factory-collaborators.html)
