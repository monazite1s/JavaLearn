# 03.04 Lambda 与 Stream · 从循环到流水线

> 源码导读 · [本章导航](../README.md) · [整条路线](../../README.md)

先打开 [流式处理.java](src/main/java/learn/c03/s04/流式处理.java)，再对照 [流式处理测试.java](src/test/java/learn/c03/s04/流式处理测试.java)。在项目根目录执行 `sh 脚本/运行.sh 03 04`。

## 前置知识

理解接口和 List，能写循环与 if。把成绩列表处理拆成两个问题：哪些分数要保留？保留下来的分数怎样显示？先在纸上写出每一步的元素类型。

## 一条流水线经过了几次遍历？

先分清数据和计算。List 存放元素，可以多次遍历。Stream 连接一组对元素的操作，只能消费一次。JavaScript 普通数组的 filter 和 map 各自立即执行并构造新数组。这里仅调用 stream().filter(...).map(...) 时，谓词还没接到第一个数。

观察顺序流 [59, 60, 85]。findFirst 向上游索要一个合格元素，59 被过滤，60 满足条件就结束，85 没有进入谓词。没有任何匹配项时得到空 Optional，orElse(-1) 再提供备用值。若上游多一个 sorted，面对无序输入一般需要先收齐候选项才能确定最小值。

看 ranked 的类型变化。filter 和 distinct 后还是 Stream<Integer>，此时 sorted 使用数字顺序。map 之后变成 Stream<String>，若到这一步才排，100分会按首字符排到 60分前面。toList 得到不可修改的列表。若需要继续添加元素，应另外收集到可修改的 ArrayList。

## 核心概念

Lambda 是实现函数式接口的一种写法。Predicate<Integer> 的 test 接收一个整数并返回布尔值，Function<Integer, String> 的 apply 把整数转换成字符串。箭头左侧声明参数，右侧可以是一条表达式，也可以是含有 return 的代码块。

Stream 描述从数据源到结果的一系列计算。filter、map、distinct、sorted 都属于中间操作，会返回新的流。findFirst 和 toList 属于终止操作，触发结果计算。前者只需要第一个匹配项，后者要收集全部结果。

## 代码结构与阅读顺序

在 IDEA 中按顺序打开下列文件，点 main 左侧的绿色三角可单独运行。在要观察的语句左侧点出红色断点，再选 Debug，用 Step Over 逐行查看变量，Step Into 进入方法。

1. [示例01_函数式接口.java](src/main/java/learn/c03/s04/示例01_函数式接口.java)
2. [示例02_惰性求值与短路.java](src/main/java/learn/c03/s04/示例02_惰性求值与短路.java)
3. [示例03_循环与流的对照.java](src/main/java/learn/c03/s04/示例03_循环与流的对照.java)

[流式处理.java](src/main/java/learn/c03/s04/流式处理.java) 保存共享实现并串联三个实验。[流式处理测试.java](src/test/java/learn/c03/s04/流式处理测试.java) 用断言检查关键结果。

### 01 单独调用两种行为

59 分没有达标，仍然可以被格式化成“59分”。这说明判断与格式化各自独立。观察 60 分的边界，再对照 labels，那里先过滤，所以未达标的值不会参与后面的转换。

### 02 观察何时执行

刚创建 matches 时 visited 仍是空列表。执行 findFirst 才依次看到 59 和 60，得到答案后无需再看 85。这里为展示顺序流的短路行为记录访问过程。日常业务逻辑应避免依赖中间操作的副作用，也不要把这段记录代码直接改为并行流。

### 03 比较两种实现

byLoop 和 labels 保留原顺序与重复值。ranked 多做去重和自然排序，把数字转成文字放在最后。若先生成文字，100分可能按字符顺序排在 60分前面。三种方法都没有修改原列表。

## 运行步骤

使用 JDK 17 和 Maven，在 java-learning 根目录执行

~~~sh
mvn -pl 03_常用API与集合/04_Lambda与Stream test exec:exec
~~~

## 预期结果

测试通过后，找到控制台里的这段程序输出。

~~~text
01 59 通过=false 标签=59分
01 60 通过=true 标签=60分
01 85 通过=true 标签=85分
02 创建流水线后 []
02 首个通过=60 访问过=[59, 60]
03 循环 [85分, 100分, 60分, 85分]
03 流 [85分, 100分, 60分, 85分]
03 去重排序 [60分, 85分, 100分]
03 原始 [85, 59, 100, 60, 85]
~~~

## 常见错误

同一条流执行终止操作后不能重复消费。需要第二个结果时从原集合重新调用 stream()。另一个差别是 Stream.toList() 得到不可修改的列表，而示例中 byLoop 返回可修改的 ArrayList。两者元素相等不代表允许的后续操作相同。

## 练习

### 1. 改成优秀成绩

把阈值抽成参数，用 89、90、91 测试阈值 90，预期只保留 90分、91分。不要在多个方法里散落同一个常量。

### 2. 只取最高两个不同分数

在 ranked 中试用 sorted(Comparator.reverseOrder())，随后 limit(2)。输入 85、100、59、85、60 应得到 100分、85分，全部不及格时应得到空列表。

## 参考资料

[Java 官方文档 · Lambda 与 Stream · 从循环到流水线](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/util/stream/Stream.html)
