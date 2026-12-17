# 请求校验与异常处理

> 源码导读 · [本章导航](../README.md) · [整条路线](../../README.md)

先打开 [请求校验.java](src/main/java/learn/c11/s03/请求校验.java)，再对照 [请求校验测试.java](src/test/java/learn/c11/s03/请求校验测试.java)。在项目根目录执行 `sh 脚本/运行.sh 11 03`。

前置知识包括 HTTP POST、JSON 对象和 Java 异常。用户提交姓名时，空对象、全是空格的姓名和只打了半个左花括号都可能收到 400。只看状态码，很难决定该提示「请填写姓名」还是「请求格式有误」。本节通过四份不同的请求正文找出每种错误被发现的位置。

## 为什么直接调用可以经过，发 HTTP 却会被挡住？

@RequestBody 让 MVC 从请求体读取数据并尝试构造 Form。只有能解析成目标类型，后续才有对象可以验证。JSON 结构损坏时，先出错的是消息读取。JSON 合法而 name 是三个空格时，字符串能正常创建，随后才轮到 @NotBlank。

@Valid 提示框架执行校验。@NotBlank 要求非 null 并至少包含一个非空白字符。约束失败时，MVC 沿异常处理路径走，当前示例用 MethodArgumentNotValidException 返回 400 和 name required。不能据此推断所有 400 都经过这个处理器。

自己创建控制器直接调用 submit，普通 Java 调用不会自动重演 HTTP 参数解析和校验。想检查约束定义就单独用 Validator，想检查客户端看到的错误正文就走一次真实 HTTP。两个测试覆盖的边界不同。

## 分步运行编号源码

用 IDE 打开根 Maven 工程，按顺序点击下列文件中 main 旁的运行按钮。也可在根目录逐条执行对应命令，最后再运行综合案例。

1. [示例01_字段约束的边界.java](src/main/java/learn/c11/s03/示例01_字段约束的边界.java)　不发 HTTP 请求，直接用校验器检查空值、空白和两端带空格的姓名。
2. [示例02_直接调用与请求校验.java](src/main/java/learn/c11/s03/示例02_直接调用与请求校验.java)　同样的空白值，分别走 Java 方法和 MVC 的校验流程。

```sh
mvn -pl 11_SpringBoot与MyBatis/03_参数校验与异常处理 compile exec:exec -Dlesson.main=learn.c11.s03.示例01_字段约束的边界
mvn -pl 11_SpringBoot与MyBatis/03_参数校验与异常处理 compile exec:exec -Dlesson.main=learn.c11.s03.示例02_直接调用与请求校验
```

## 先把输入拆成两道检查

打开 [请求校验.java](src/main/java/learn/c11/s03/请求校验.java)，先读 post。客户端把字符串当作请求正文发送，Content-Type 声明内容格式为 application/json。这个头决定了接收方应如何解释字节。把一段看起来像 JSON 的文本以错误的媒体类型发送，可能在选择读取方式时就失败，还来不及检查姓名。

第一道检查发生在读取 @RequestBody 时。框架尝试把 JSON 转成 Form 记录。只发送一个左花括号，连完整对象都读不出来，后面的字段约束没有机会执行。发送一对完整花括号则语法正确，姓名字段在当前配置下得到 null。

第二道检查由 @Valid 触发。@NotBlank 同时排除 null、空字符串和纯空白。字段通过后才调用 submit 拼接问候。直接用 new 创建 Form，或在 Java 中直接调用普通方法，都不会凭空触发这一整套 MVC 校验流程。第二个编号实验会把同一份空白姓名分别送进这两条路径。

## 为什么都是 400，内容却不同

invalid 使用 @ExceptionHandler 指定它负责处理的异常类型。字段不符合要求时，方法参数校验失败，处理器构造固定文本 name required。读取失败走的是另一种异常，因此使用框架提供的错误响应。若把所有异常都捕获后统一返回姓名为空，调用方可能反复填写一个原本有效的姓名，真正的格式问题却始终没解决。

## 运行与预期结果

在 java-learning 根目录使用 JDK 17 和 Maven 执行

```sh
mvn -pl 11_SpringBoot与MyBatis/03_参数校验与异常处理 test exec:exec
```

依次对照四份输入。Ada 得到 200 和 Hello Ada。空对象和只包含空格的姓名都返回 400 和 name required。残缺的 JSON 也返回 400，内容却不再是那条字段提示。[请求校验测试.java](src/test/java/learn/c11/s03/请求校验测试.java) 针对最后一种情况只判断状态和是否误用了字段提示，因为框架错误正文可能包含时间，不适合整段写死。另一个容易忽略的细节是非空校验不会自动去掉姓名两端的空格。

## 练习与验收

1. 增加两端有空格的有效姓名，先观察保留空格的结果，再在 submit 里用 strip 清理。应返回 Hello Ada，纯空格仍为 400。
2. 给 HttpMessageNotReadableException 单独增加处理方法，约定错误正文为 invalid JSON。残缺输入应得到新提示，合法空对象依旧得到 name required。

[官方参考 · 请求校验与异常处理](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller/ann-validation.html)
