# 13.00 键的生命周期 · 从写入到过期

> 源码导读 · [本章导航](../README.md) · [整条路线](../../README.md)

先打开 [键的生命周期.java](src/main/java/learn/c13/s00/键的生命周期.java)，再对照 [键的生命周期测试.java](src/test/java/learn/c13/s00/键的生命周期测试.java)。在项目根目录执行 `sh 脚本/运行.sh 13 00`。

## 前置知识

会用 try 管理资源，理解回调函数和键值映射。先在终端执行 redis-server --version，确认本机能够找到服务程序。本节无需手动启动 Redis。

## 一个键从写入到消失，客户端分别能知道什么？

book:42:title 是一个完整的键名，冒号只是便于人阅读的命名习惯。Lettuce 将 Java 调用编码为 Redis 命令发送到独立进程。这里使用同步接口，当前线程会等响应，即便 Redis 的键值访问很快，也不能把网络往返当成一次本地 Map.get。

SET 写入值，EX 同时给出秒数。TTL 正数表示剩余整秒，0 也可能仍未消失，-1 表示键存在但没有到期时间，-2 表示目前不存在。单靠 -2 无法分辨它是从未写过、刚过期，还是被主动删除。示例使用 EXPIRE 0 主动移除，避免靠等待整整一分钟做测试。

NX 让写入仅在键缺失时成功。若先 GET 发现没有，再 SET，两个请求可能先后都判断为空。把条件与写入合进一条命令能消除这一步的竞争。它仍然不是完整的分布式锁协议，操作超过有效期或释放时误删别人的占位都要另外解决。

[SET 选项](https://redis.io/docs/latest/commands/set/) · [TTL 返回值](https://redis.io/docs/latest/commands/ttl/)

## 核心概念

把一本书的编号和字段名组合成 book:42:title，可以用同一个键保存和查找书名。冒号只是命名约定。GET 查值，TTL 查看剩余秒数，它们分别回答“现在有什么”和“还保留多久”。正数代表还有可用时间，0 可能表示剩余时间不足一秒，-1 表示当前键没有期限，-2 表示键不存在。

公共类 临时缓存服务 仅在回环地址创建独立临时实例，使用动态端口与随机口令。withRedis 建立 Lettuce 连接，将同步命令交给回调，最后依次释放连接、客户端线程和本次临时服务。已有 Redis 实例不会参与实验。

## 代码结构与阅读顺序

在 IDEA 里按下面的顺序打开文件。点 main 左侧的绿色三角可以单独运行。在要观察的语句左边点出断点，再选 Debug，使用 Step Into 进入共享实现。

1. [示例01_有值与无期限.java](src/main/java/learn/c13/s00/示例01_有值与无期限.java)
2. [示例02_过期前后的读数.java](src/main/java/learn/c13/s00/示例02_过期前后的读数.java)
3. [示例03_仅首次写入.java](src/main/java/learn/c13/s00/示例03_仅首次写入.java)

[键的生命周期.java](src/main/java/learn/c13/s00/键的生命周期.java) 保存共享实现并依次运行三个实验。[键的生命周期测试.java](src/test/java/learn/c13/s00/键的生命周期测试.java) 验证关键结果与边界。

### 01 普通写入的隐含影响

先预测一个没有写过的键会得到什么。第一次 SET 使 TTL 从 -2 变为 -1。再用 EX 选项写入带期限的新标题。最后一次普通 SET 看似只是修改标题，实际把有效期一并清掉。调试时可在每次写入后查看返回值。

### 02 到期以后还剩什么

inspect 先检查期限参数，再启动实验。用同一条 SET 写入值与期限，可以避免分两条命令时客户端中途退出、旧值长期残留。这里主动执行 EXPIRE 0 立即失效，得到空值和 -2。这个实验验证失效后的观察结果，没有等待自然到期。

### 03 判断谁先占用

NX 要求键不存在时才写入。第一次写入返回 OK，第二次条件不满足，Lettuce 返回 null。交换甲乙顺序，保留的读者随之变化。检查和写入由服务端在同一条命令完成。

## 运行步骤

在 java-learning 根目录使用 JDK 17 和 Maven 运行本节，或只运行第一个实验。

~~~sh
sh 脚本/运行.sh 13 00
sh 脚本/运行.sh 13 00 01
~~~

也可以直接执行 Maven 命令。

~~~sh
mvn -am -pl 13_Redis与缓存/00_键与过期时间 test exec:exec
~~~

## 预期结果

运行整节时，留意下列带编号的输出。

~~~text
01 初始值=null TTL=-2
01 普通写入=Java TTL=-1
01 设置有效期=true
01 覆盖后 TTL=-1
02 期限=60 标题=Java 剩余时间合理=true
02 过期后值=null TTL=-2
02 期限=120 标题=Java 剩余时间合理=true
02 过期后值=null TTL=-2
03 先到=甲 第一次=OK 第二次=null 保留=甲
03 先到=乙 第一次=OK 第二次=null 保留=乙
~~~

## 继续实验　阅读记录的五种结构

[示例04_阅读记录的五种结构.java](src/main/java/learn/c13/s00/示例04_阅读记录的五种结构.java) · [阅读记录的五种结构测试.java](src/test/java/learn/c13/s00/阅读记录的五种结构测试.java)

从项目根目录运行 `sh 脚本/运行.sh 13 00 04`。

按 Ada、Lin、Ada 的顺序，历史列表长度依次是 1、2、3，独立读者数依次是 1、2、2，42 号书阅读量依次是 1、2、3。最终 ZRANGE 按分数升序得到 book:7、book:42。若要最高在前，需要选择逆序查询。读者数和次数是两个指标，不能靠其中一个恢复另一个。

[Redis 数据类型](https://redis.io/docs/latest/develop/data-types/) · [ZRANGE](https://redis.io/docs/latest/commands/zrange/)

## 常见错误

先 GET 看到空，再 SET 写入，中间可能插入另一个客户端的操作。NX 避免了这个窗口，但示例只演示一次条件写入，没有实现带所有权校验和安全释放的分布式锁。剩余秒数会随调试暂停而减少，断言时应检查范围。

## 练习

1. 把实验一的最后一步改成带 EX 的 SET。确认标题被更新且 TTL 仍为正数，避免断言它恰好等于 60。
2. 在同一条连接上模拟占用过期。甲先写入，乙被拒绝，执行 EXPIRE 0 后让乙再尝试。预期返回依次为 OK、null、OK，最终读到乙。

## 参考资料

[Redis SET](https://redis.io/docs/latest/commands/set/) · [TTL](https://redis.io/docs/latest/commands/ttl/) · [EXPIRE](https://redis.io/docs/latest/commands/expire/)
