# 配置来源与优先级

> 源码导读 · [本章导航](../README.md) · [整条路线](../../README.md)

先打开 [配置读取.java](src/main/java/learn/c10/s02/配置读取.java)，再对照 [配置读取测试.java](src/test/java/learn/c10/s02/配置读取测试.java)。在项目根目录执行 `sh 脚本/运行.sh 10 02`。

前置知识包括 Map、字符串到整数的转换和 Spring Bean。给商品列表选一个分页大小，代码中写了二十，基础配置里写了十二，临时调试时又改成五。哪一个值会传给查询逻辑？如果把五写成了无法识别的字符串，程序能不能自动换回十二？

## 配置值从哪来，什么时候变成对象里的数字？

Environment 可以按顺序查询多份 PropertySource。这里先把 defaults 放到最前，再把 lesson 放到最前。第二次 addFirst 改变了查找顺序，lesson 先被问到。高优先级来源没有这个键才继续往下找，拼错的键和正确的键是两个不同的名字。

getProperty 要求 Integer，来源可以给字符串。若找到了文本 30，转换后得到整数 30。若所有来源都缺少该键才使用默认值 20。若已命中却不能转换，错误不会自动变成默认值。查到了负数还要额外做业务范围校验。

先安排属性来源，再 register 配置类，然后 refresh 触发容器创建普通的非懒加载单例。Settings 在工厂方法执行时已捕获一个整数，之后修改原 Map 不会让旧实例自动重算。这里是手工组合的 Spring Environment，不可直接当成完整 Spring Boot 的默认优先级表。

## 分步运行编号源码

用 IDE 打开根 Maven 工程，按顺序点击下列文件中 main 旁的运行按钮。也可在根目录逐条执行对应命令，最后再运行综合案例。

1. [示例01_属性来源顺序.java](src/main/java/learn/c10/s02/示例01_属性来源顺序.java)　交换两个属性来源的位置，观察同一个键如何取到不同值。
2. [示例02_配置读取时机.java](src/main/java/learn/c10/s02/示例02_配置读取时机.java)　刷新后替换配置，比较实时查值和已经构造好的记录。

```sh
mvn -pl 10_Spring核心/02_配置来源与优先级 compile exec:exec -Dlesson.main=learn.c10.s02.示例01_属性来源顺序
mvn -pl 10_Spring核心/02_配置来源与优先级 compile exec:exec -Dlesson.main=learn.c10.s02.示例02_配置读取时机
```

## 把读取配置和创建对象分开

先读 [配置读取.java](src/main/java/learn/c10/s02/配置读取.java) 中的 Settings。它只保存一个 int，使用者可以直接调用 size()，不必知道原始值来自字符串还是整数。负责读取配置的是 settings 工厂方法。它向 Environment 请求键 lesson.page.size，指定目标类型为 Integer，最后一个参数 20 是未找到值时的缺省值。

再看 load 的两个重载。一张表时它会补上一张空的基础表。两张表时先创建尚未刷新的上下文，再取得属性来源集合，把每张 Map 包成带名字的 MapPropertySource。这里要分清两种名字。defaults 和 lesson 便于标识整张表，真正用来查值的键始终是 lesson.page.size。

## 跟着同一个键查两张表

1. 先把基础表放到最前，再把覆盖表也放到最前。第二次 addFirst 会把已有来源往后推，所以覆盖表排第一。若把这两行调换，基础表就会遮住调试值。
2. register 登记配置类。执行 refresh 时，容器开始实例化普通单例，调用工厂方法。覆盖表有目标键就取它，没有才向后继续查。即使覆盖表里有许多别的键，也不会阻止读取基础表的分页值。
3. 找到字符串后，再把它转换为整数。五可以正常转换，负一也可以。这里没有检查分页大小必须为正。若输入 oops，已经找到了键，只是无法转换，因此不会退回下一张表。错误发生在创建对象期间，外层会看到 Bean 创建异常。

## 运行与预期结果

在 java-learning 根目录使用 JDK 17 和 Maven 执行

```sh
mvn -pl 10_Spring核心/02_配置来源与优先级 test exec:exec
```

在未设置同名系统属性或环境变量的情况下，前四个值依次为 20、12、5、-1。最后一次故意启动失败，可能先出现容器警告，随后输出根因 NumberFormatException。[配置读取测试.java](src/test/java/learn/c10/s02/配置读取测试.java) 既检查了覆盖操作，也把错误值放在有效基础值之前。这个组合可以防止有人把转换失败悄悄吞掉。另一个常见错误是在 refresh 之后才加入配置，已经建立的记录对象不会自己重新计算字段。

## 练习与验收

1. 在覆盖表只放一个拼错的键 lesson.page.szie，基础表仍为十二。结果应为 12，改正后应变成 5。
2. 在 Settings 的紧凑构造器中把范围限定为一至一百。更新原先接受负数的测试，确认零和一百零一启动失败，一和一百能正常读取。

[官方参考 · 配置来源与优先级](https://docs.spring.io/spring-framework/reference/core/beans/environment.html)
