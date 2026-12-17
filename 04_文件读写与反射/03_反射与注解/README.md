# 04.03 反射与注解 · 用元数据生成课程卡片

> 源码导读 · [本章导航](../README.md) · [整条路线](../../README.md)

先打开 [注解解析.java](src/main/java/learn/c04/s03/注解解析.java)，再对照 [注解解析测试.java](src/test/java/learn/c04/s03/注解解析测试.java)。在项目根目录执行 `sh 脚本/运行.sh 04 03`。

## 前置知识

能创建对象，理解 Class<?> 可以指代某个尚未指定的类型，也知道怎么沿着异常的 cause 查看原因。本节只访问自己编写的公开方法。

## 注解写在类上，谁让它真正生效？

对象保存实例数据，Class 对象描述这个类型本身。course.getClass() 从对象拿实际类型，Course.class 直接写出已知类型。Class<?> 表示某个尚未确定的类型描述。反射让程序在运行阶段再查询声明、挑选方法并发起调用。

Label 的 Target 把使用位置限制在类型声明上，Retention(RUNTIME) 使运行时的反射代码能读取它。只写注解不会自动执行任何逻辑，必须有代码去获取它并根据值作决定。若保留策略只是 CLASS，编译产物可以有注解，运行时反射却读不到。

先用 getMethod 按公开方法名和形参类型精确查找。summary(int) 和 summary(Integer) 是不同签名，查找阶段不自动装箱补救。再用 invoke 指定接收对象和实参。若方法内自己抛异常，调用者会拿到 InvocationTargetException，需要解开 cause 看业务根因。查找失败时方法体根本没运行。

## 核心概念

反射允许程序在运行时检查类型、查找成员并调用方法。Course.class 是通过类名得到的类型描述，course.getClass() 从具体对象取得实际类型。两个 Course 对象可以保存不同的标题，却共用同一个类型描述。

注解给程序元素附加元数据。@Target(ElementType.TYPE) 限定 Label 的标注位置，@Retention(RetentionPolicy.RUNTIME) 让运行时反射可以读取它。注解本身不会自动修改页面标题，真正使用标注的是 name 方法。理解这种分工，有助于以后阅读框架的注解配置。

## 代码结构与阅读顺序

在 IDEA 中按顺序打开下列文件，点 main 左侧的绿色三角可单独运行。在要观察的语句左侧点出红色断点，再选 Debug，用 Step Over 逐行查看变量，Step Into 进入方法。

1. [示例01_读取类型注解.java](src/main/java/learn/c04/s03/示例01_读取类型注解.java)
2. [示例02_动态调用方法.java](src/main/java/learn/c04/s03/示例02_动态调用方法.java)
3. [示例03_区分查找与执行异常.java](src/main/java/learn/c04/s03/示例03_区分查找与执行异常.java)

[注解解析.java](src/main/java/learn/c04/s03/注解解析.java) 保存共享实现并串联三个实验。[注解解析测试.java](src/test/java/learn/c04/s03/注解解析测试.java) 用断言检查关键结果。

### 01 查找标签与默认值

先看 Label 的声明和 Course 上的使用位置，再进入 name。getAnnotation 找到标签时读取 value。String 与 Integer 没有这个标注，会走默认分支，显示简单类名。

### 02 把查找和执行分开

getMethod 根据公开方法名和准确的参数类型定位 summary。得到的 Method 描述怎样调用这个方法，尚未绑定具体对象。invoke 的第一个参数指定接收者，后面的参数才传给业务方法。换一门课程就会得到另一个标题。观察直接调用和反射调用结果是否一致。

### 03 区分两类失败

查找时写成 Integer.class，无法匹配声明为 int 的参数，抛出 NoSuchMethodException。传入负课时时方法已经找到，进入业务代码后才抛出异常。反射层将其包装为 InvocationTargetException，使用 getCause 获取具体原因。

## 运行步骤

使用 JDK 17 和 Maven，在 java-learning 根目录执行

~~~sh
mvn -pl 04_文件读写与反射/03_反射与注解 test exec:exec
~~~

## 预期结果

测试通过后，找到控制台里的这段程序输出。

~~~text
01 同一类型=true
01 Course -> 课程
01 String -> String
01 Integer -> Integer
02 返回类型=String
02 直接调用=Java 共2节
02 反射调用=Java 共2节
02 换个实例=课程 SQL 共3节
03 查找阶段=NoSuchMethodException
03 执行阶段=InvocationTargetException
03 原因=课时不能为负
~~~

## 常见错误

不要以为普通调用能自动拆箱，反射查找也会代替你选择重载。查找依赖声明签名。另一个错误是直接对缺失注解调用 value，导致空指针。类和方法在编译时已确定时，直接调用通常更清晰，也能提前发现拼写错误。

## 练习

### 1. 新增标签类型

创建一个标注为“讲师”的 Teacher 类，先验证 name 返回讲师，再移除注解，确认回退为 Teacher。

### 2. 添加无参重载

给 Course 增加 summary()，默认课时为 1。分别用 getMethod("summary") 和带 int.class 的版本查找，验证 Java 课程能输出 1 节和 3 节，且两个 Method 的参数个数不同。

## 参考资料

[Java 官方文档 · 反射与注解 · 用元数据生成课程卡片](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/lang/reflect/Method.html)
