# REST API 与资源路径

> 源码导读 · [本章导航](../README.md) · [整条路线](../../README.md)

先打开 [图书接口.java](src/main/java/learn/c11/s01/图书接口.java)，再对照 [图书接口测试.java](src/test/java/learn/c11/s01/图书接口测试.java)。在项目根目录执行 `sh 脚本/运行.sh 11 01`。

前置知识包括 HTTP 状态码、Java 记录类和 Spring 容器。图书接口收到三个请求，编号分别为 1、2 和 abc。后两次都拿不到图书，为什么一次是 404，另一次却是 400？把这三次请求放在同一台服务器里观察，可以把网址解析、业务查询、响应编码三件事分清。

## 前端收到的 JSON 从哪里来？

HTTP 报文先由服务器接收。Spring MVC 的 DispatcherServlet 找到与 GET 和 /books/{id} 匹配的方法，将路径片段转换成参数声明的 int。若传入 abc，转换阶段就会失败，控制器方法体来不及执行。路径根本没匹配和路径匹配后类型错误要分开查。

@RestController 让返回对象参与响应体处理。在本例的 JSON 请求中，ResponseEntity 决定状态与正文，消息转换器把 Book 的 id、title 写成 JSON。Java 方法返回的是对象，客户端读到的是字节经过解码和 JSON 解析后的结果。单独 new 图书接口 再调用 book 并没有覆盖这些中间步骤。

用三个值定位边界。1 进入方法，返回 200 和图书数据。2 也进入方法，但没有对应图书，返回 404。abc 不能转换到 int，通常得到 400。测试 404 时还要确认是业务没有数据，还是请求拼错了路径。

## 分步运行编号源码

用 IDE 打开根 Maven 工程，按顺序点击下列文件中 main 旁的运行按钮。也可在根目录逐条执行对应命令，最后再运行综合案例。

1. [示例01_控制器的返回对象.java](src/main/java/learn/c11/s01/示例01_控制器的返回对象.java)　直接传入整数，检查控制器返回的 Java 对象。
2. [示例02_路径变量的类型转换.java](src/main/java/learn/c11/s01/示例02_路径变量的类型转换.java)　只改变路径变量，观察可转换和不可转换的输入。

```sh
mvn -pl 11_SpringBoot与MyBatis/01_REST接口与状态码 compile exec:exec -Dlesson.main=learn.c11.s01.示例01_控制器的返回对象
mvn -pl 11_SpringBoot与MyBatis/01_REST接口与状态码 compile exec:exec -Dlesson.main=learn.c11.s01.示例02_路径变量的类型转换
```

## 从普通方法走到 HTTP 接口

读 [图书接口.java](src/main/java/learn/c11/s01/图书接口.java) 的时候，先只看 book 方法的输入与输出。它要求一个 int，只有数字一有对应图书。成功时 new Book 创建一条记录，包含编号和书名。ResponseEntity.ok 把记录和成功状态放在一起。找不到书时，notFound().build() 构造无正文的响应。本例用条件判断代替真实书库，便于集中观察接口行为。

接下来再加上注解。@RestController 表明返回的内容要写进 HTTP 响应。@GetMapping 用路径模板匹配请求，其中大括号占据一个路径段。@PathVariable 把这个位置的文本绑定到参数 id。先别急着看 JSON，在方法第一行设断点，依次发送三次请求，注意断点实际只会命中两次。

## 逐次检查输入流向

1. 请求 /books/1 时，字符串能转换为整数。控制器返回记录，消息转换器把它编码为 JSON。客户端看见的双引号和花括号是在这一层生成的，直接调用记录的 toString 并不会得到同样的文本。
2. 请求 /books/2 时，路径和类型都符合要求，方法正常执行，由业务判断返回 404。客户端应该先读状态再决定能否把正文当作一本书。
3. 请求 /books/abc 时，路径形式仍能匹配，但是不能把 abc 交给整数形参。框架在调用控制器前就会给出 400。即使一串字符全是数字，超出 int 范围也会失败。

## 运行与预期结果

在 java-learning 根目录使用 JDK 17 和 Maven 执行

```sh
mvn -pl 11_SpringBoot与MyBatis/01_REST接口与状态码 test exec:exec
```

start 把服务绑定到本机随机端口。启动完成后从运行环境读取实际号码，同一轮实验复用这个端口。三次输出分别为 200、404、400。第一份 JSON 同时包含编号 1 和书名 Java。[图书接口测试.java](src/test/java/learn/c11/s01/图书接口测试.java) 还检查了媒体类型、空正文和超出范围的参数。常见错误是让方法返回一个写着「查无此书」的字符串，却保留默认成功状态。客户端按状态分类时就会把这次失败当成成功。

## 练习与验收

1. 添加编号为二的图书，把缺失样本改为三。观察前两本的 JSON 均返回自己的编号和书名，而第三本仍为 404。
2. 为零和负数添加显式校验，约定非正编号返回 400。用 -1、abc 和一个正的未知编号测试，在断点里确认前两者虽状态相同，进入控制器的次数却不同。

[官方参考 · REST API 与资源路径](https://spring.io/guides/gs/rest-service)
