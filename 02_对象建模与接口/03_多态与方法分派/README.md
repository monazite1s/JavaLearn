# 02.03 多态 · 谁决定调用哪段代码

> 源码导读 · [本章导航](../README.md) · [整条路线](../../README.md)

先打开 [票种汇总.java](src/main/java/learn/c02/s03/票种汇总.java)，再对照 [票种汇总测试.java](src/test/java/learn/c02/s03/票种汇总测试.java)。在项目根目录执行 `sh 脚本/运行.sh 02 03`。

## 前置知识

能读 extends 与 @Override，能用增强 for 遍历数组。先预测：把一张免票放进 Ticket 类型的变量，再询问价格，会变成普通票的 20 元吗？

## 同一张免票为什么一会儿叫一般票，一会儿又免费？

把 FreeTicket free 赋给 Ticket asTicket 只改变可以使用哪些成员的静态视角。对象没有被复制，里面也没有凭空多出一张普通票。编译器看不到 asTicket.reason()，因为 Ticket 没承诺这个方法。

第一步在编译期。classify 有两个同名签名，实参表达式 free 的声明类型更具体，选 FreeTicket 版本。asTicket 的声明类型只有 Ticket，选 Ticket 版本。即使运行时知道它是免票，也不会重新做一次重载选择。

第二步在运行期。asTicket.price() 的签名已确定，虚方法实现由接收者的实际类型决定。FreeTicket 覆盖了 price，于是结果为 0。total 只要依赖这个公共入口，就能汇总未来加入的票种。字段访问和静态方法不套用这条重写规则。

## 核心概念

先区分两个时刻。编译时，变量的声明类型决定允许通过它调用哪些成员，也影响从多个重载方法里选择哪个签名。运行时，对可重写的实例方法，JVM 根据对象实际类型寻找执行的版本。这里把前者称为静态类型，把变量所指对象的类型称为动态类型。

把 FreeTicket 赋给 Ticket 变量是一种向上转型。这个操作没有产生第二个对象，原来写在子类里的行为仍然存在。先盯住同一个对象，只改变访问它的变量类型，就能把两种选择规则分开观察。

## 代码结构与阅读顺序

在 IDEA 中按顺序打开下列文件，点 main 左侧的绿色三角可单独运行。在要观察的语句左侧点出红色断点，再选 Debug，用 Step Over 逐行查看变量，Step Into 进入方法。

1. [示例01_向上转型.java](src/main/java/learn/c02/s03/示例01_向上转型.java)
2. [示例02_重载与重写.java](src/main/java/learn/c02/s03/示例02_重载与重写.java)
3. [示例03_混合票种汇总.java](src/main/java/learn/c02/s03/示例03_混合票种汇总.java)

[票种汇总.java](src/main/java/learn/c02/s03/票种汇总.java) 保存共享实现并串联三个实验。[票种汇总测试.java](src/test/java/learn/c02/s03/票种汇总测试.java) 用断言检查关键结果。

### 01 追踪重写

在第一组输出前查看 free 和 asTicket。两个引用都指向 FreeTicket。编译器能在 Ticket 上找到 price，因此允许调用。运行时进入 FreeTicket.price，两次都返回 0。getClass 显示真实类型，便于观察。

### 02 追踪重载

classify 有两个不同参数列表。传入 free 时选择更具体的版本；传入 asTicket 时编译器只知道它是一张 Ticket，选择普通参数版本。若确实需要免票独有的 reason，先通过 instanceof 判断，匹配成功后用 gift 安全访问。

### 03 消除按类型计价的分支

观察循环中同一行 ticket.price() 分别算出 20、0、10、20。total 只负责加法，票种负责价格。空篮没有元素，sum 就保留初始值 0。

## 运行步骤

使用 JDK 17 和 Maven，在 java-learning 根目录执行

~~~sh
mvn -pl 02_对象建模与接口/03_多态与方法分派 test exec:exec
~~~

## 预期结果

测试通过后，找到控制台里的这段程序输出。

~~~text
01 实际类型 FreeTicket
01 两次计价 0 / 0
02 重载 免票参数 / 一般票参数
02 免票来源 活动赠送
03 Ticket 本张=20 小计=20
03 FreeTicket 本张=0 小计=20
03 HalfTicket 本张=10 小计=30
03 Ticket 本张=20 小计=50
总额=50 空篮=0
~~~

## 常见错误

不能通过 asTicket.reason() 直接访问子类新方法，即使运行时它确实指向免票。无条件强制转换也有风险，普通票会触发 ClassCastException。若每种票都需要描述来源，可把这个行为提升为父类方法，避免逐一判断类型。

## 练习

### 1. 调整票篮顺序

把半价票放到开头，再添加一张免票。预测各步小计，验证总价仍是 50，并说明顺序为何只影响过程。

### 2. 增加固定减价票

创建 DiscountTicket，使用父类价格减 3。用普通票、减价票、免票组成数组，验证总价 37。保持 total 不变，并预测 classify 接收新票时选中的版本。

## 参考资料

[Java 官方文档 · 多态 · 谁决定调用哪段代码](https://dev.java/learn/inheritance/)
