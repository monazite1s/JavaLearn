# Servlet 与查询参数

> 源码导读 · [本章导航](../README.md) · [整条路线](../../README.md)

先打开 [请求参数.java](src/main/java/learn/c09/s01/请求参数.java)，再对照 [请求参数测试.java](src/test/java/learn/c09/s01/请求参数测试.java)。在项目根目录执行 `sh 脚本/运行.sh 09 01`。

前置知识包括 HTTP 的路径、查询串、继承与方法重写。给问候服务发一条请求，名字写错和地址写错会走同一个分支吗？本节把这两种失误分开，沿着 Tomcat 找到真正负责做判断的代码。

## 同样没拿到名字，为什么一个 404，一个 400？

容器先把收到的 HTTP 报文变成请求与响应对象，再按映射找到 Servlet。这里注册的是精确路径 /hello，末尾多一个斜线就可能根本到不了 Greeting。路径命中后，继承的 service 才根据 GET 选择 doGet。排查时先问断点能不能命中。

doGet 从当前请求取 name。没有这个参数可能得到 null，写了 name= 却没有内容则可能是空串。示例把无效姓名当成 400。这和容器找不到入口是两类失败。姓名放在局部变量里，让不同请求各用各的值。若改为实例字段，一个共享 Servlet 可能把两个人的请求混在一起。

对 A+B&C，要编码的是参数值。表单风格的查询参数解析可能把裸加号当成空格，& 则用来分隔参数。先编码得到 A%2BB%26C，再拼到 name= 后面。服务端拿到解析后的值时无需再解码一次。设置响应编码应早于取得 Writer。

## 分步运行编号源码

用 IDE 打开根 Maven 工程，按顺序点击下列文件中 main 旁的运行按钮。也可在根目录逐条执行对应命令，最后再运行综合案例。

1. [示例01_查询值编码.java](src/main/java/learn/c09/s01/示例01_查询值编码.java)　对比原样拼接和只编码参数值，观察加号如何保留下来。
2. [示例02_路由和参数校验.java](src/main/java/learn/c09/s01/示例02_路由和参数校验.java)　固定参数，切换路径，找出先判断地址还是先校验姓名。

```sh
mvn -pl 09_Web请求处理/01_Servlet与参数解析 compile exec:exec -Dlesson.main=learn.c09.s01.示例01_查询值编码
mvn -pl 09_Web请求处理/01_Servlet与参数解析 compile exec:exec -Dlesson.main=learn.c09.s01.示例02_路由和参数校验
```

## 一个请求先经过哪几层

在 [请求参数.java](src/main/java/learn/c09/s01/请求参数.java) 里从 requestPath 往下读。Tomcat 是 Servlet 容器，负责监听连接、解析请求并选择处理对象。addContext 的空字符串把应用放在根路径。addServlet 把 Greeting 实例登记为 hello，addServletMappingDecoded 再把网址路径 /hello 关联到这个名字。登记名只是容器内部的索引，即使换成 greetingHandler，保持两处名字一致，用户访问的路径仍可以是 /hello。

收到 `GET /hello?name=Ada` 后，Tomcat 先按路径找到实例，继承来的 HttpServlet.service 根据方法选择 doGet。此时 req 已经是解析好的请求，resp 用来组织响应。把断点打在 getParameter 这一行，再试 /other，就能观察到后者根本没有执行这里的代码。

## 同一个参数的三种空值

手动演算 `name == null || name.isBlank()`。没有 name 时取到 null，左边成立，右边不会执行。写成 `?name=` 会得到空字符串。写成 `?name=%20` 则会解码成一个空格。后两种都被 isBlank 拦住。若把判断顺序对调，缺参数时先调用空引用的方法，就会引入服务器异常。

通过检查后，先声明文本编码，再向 writer 写问候。姓名存放在方法局部变量中。实际运行的容器可以让多个请求同时调用一个实例，如果把姓名存进实例字段，后到的请求可能覆盖前一个人的数据。这里为了让每次实验都能独立清理，requestPath 在返回前会停止容器并删除自己的临时目录。

## 运行与预期结果

在 java-learning 根目录使用 JDK 17 和 Maven 执行

```sh
mvn -pl 09_Web请求处理/01_Servlet与参数解析 test exec:exec
```

忽略 Tomcat 启停日志，找五行「实验」。前两次分别得到 200、Hello Ada 和 200、Hello 小 林。main 只编码参数值，空格会变成加号。接下来缺参和纯空格均得到 400，方括号内为空。最后路径不匹配得到 404。[请求参数测试.java](src/test/java/learn/c09/s01/请求参数测试.java) 还覆盖了显式空字符串，方便分辨容器行为和方法内的校验。

还有一个容易漏掉的时机问题。响应一旦提交，状态码和头部就不能随意改写。先写出问候并刷新缓冲区，再发现姓名为空才想改成错误状态，会让客户端看到不一致的结果。当前分支先校验，错误时立刻返回，因此不会接着写出问候。

## 练习与验收

1. 将 `A+B` 交给 URLEncoder 编码，检查返回的姓名。编码后应收到加号，直接传 `?name=A+B` 则会收到空格。
2. 增加一个路径 /hi 指向同一个登记名。不复制 doGet，补测试验证 /hi 带姓名时返回 200，缺参数时为 400，原来的 /other 仍为 404。

[官方参考 · Servlet 与查询参数](https://tomcat.apache.org/tomcat-11.0-doc/servletapi/jakarta/servlet/http/HttpServlet.html)
