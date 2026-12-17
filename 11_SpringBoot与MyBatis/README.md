# 11　SpringBoot与MyBatis

[返回总目录](../README.md) · 概念与实践

## 读一个 Spring Boot 项目时先找哪几个文件

先看小节 pom.xml 引入了哪些 starter，再从带 @SpringBootApplication 的类找启动点。Spring Boot 按依赖、配置和已有 Bean 决定启用哪些自动配置。Spring MVC 处理请求，MyBatis 把 Java 方法和 SQL 对应起来。引入框架后，表结构、业务规则、返回字段和事务范围仍需要自己设计。

```text
请求路径与 JSON → Controller 绑定和校验 → Service 在事务内执行业务
                     ↑                           ↓
             状态码和响应对象 ← 结果或错误       Mapper → SQL → 表与约束
```

00 拆解容器的启动时机。01、02 分别运行图书 HTTP 接口与数据库映射，它们是两个独立的小节。03 观察请求在哪一步被拒绝。04 选读，想用 fetch 手动联调或追踪反序列化时再看。05 把图书查询、借阅和失败回滚放进同一个进程，适合读完前四节后动手。

## 先分清启动链与请求链

启动只执行一轮装配。每个请求到达时执行的是另一条路径。把两者混在一起，很容易以为每次请求都会创建一个控制器或重新加载 SQL。

```text
启动    main → SpringApplication.run → 读取配置、注册 Bean
            → 建立 Web 映射、数据源和 Mapper 代理 → 就绪
请求    HTTP → DispatcherServlet → 找到处理方法 → 参数绑定、校验
            → Controller → Service 的事务代理 → Mapper 的 SQL → 数据库
返回    数据库结果 → Java 对象 → 完成事务 → 序列化 HTTP 响应
```

这张图以 11.05 的成功请求为例，00 可以只启动非 Web 应用，01 还没有数据库。Controller 管请求与状态码，Service 维护业务规则并定义事务边界，Mapper 明确读写哪些行，数据库约束守住最终状态。每层都应该能说出它的输入与成功条件。

推荐先走 00、01、02、03、05。04 是单独的输入契约练习。遇到报错按下面的顺序定界。

| 现象 | 优先核实 | 无需先改什么 |
| --- | --- | --- |
| 进程尚未就绪已失败 | 第一条装配异常、候选 Bean、数据源配置 | 客户端 URL |
| 请求到服务器但断点没有命中 | 方法、路径、媒体类型、绑定与校验 | SQL |
| 进入服务却返回冲突 | 条件 UPDATE 行数、唯一约束与异常根因 | JSON 格式 |
| 返回冲突但可借量还是少了 | 异常是否穿过事务代理、两条写入是否共用事务 | 前端提示文案 |

[Spring Boot 自动配置](https://docs.spring.io/spring-boot/reference/using/auto-configuration.html) · [Spring MVC](https://docs.spring.io/spring-framework/reference/web/webmvc.html) · [MyBatis Spring Mapper](https://mybatis.org/spring/mappers.html)

## 小节与源码

建议先打开主类，按注释跟进调用，再点进具体实验。只想检查一个结论时，直接运行对应测试。

| 小节讲义 | 先读源码 | 对照测试 |
| --- | --- | --- |
| [00_应用启动与配置](00_应用启动与配置/README.md) | [应用启动](00_应用启动与配置/src/main/java/learn/c11/s00/应用启动.java) | [应用启动测试](00_应用启动与配置/src/test/java/learn/c11/s00/应用启动测试.java) |
| [01_REST接口与状态码](01_REST接口与状态码/README.md) | [图书接口](01_REST接口与状态码/src/main/java/learn/c11/s01/图书接口.java) | [图书接口测试](01_REST接口与状态码/src/test/java/learn/c11/s01/图书接口测试.java) |
| [02_MyBatis数据访问](02_MyBatis数据访问/README.md) | [图书映射](02_MyBatis数据访问/src/main/java/learn/c11/s02/图书映射.java) | [图书映射测试](02_MyBatis数据访问/src/test/java/learn/c11/s02/图书映射测试.java) |
| [03_参数校验与异常处理](03_参数校验与异常处理/README.md) | [请求校验](03_参数校验与异常处理/src/main/java/learn/c11/s03/请求校验.java) | [请求校验测试](03_参数校验与异常处理/src/test/java/learn/c11/s03/请求校验测试.java) |
| [04_前后端联调](04_前后端联调/README.md) | [报价接口](04_前后端联调/src/main/java/learn/c11/s04/报价接口.java) | [报价接口测试](04_前后端联调/src/test/java/learn/c11/s04/报价接口测试.java) |
| [05_图书借阅与事务](05_图书借阅与事务/README.md) | [借阅应用](05_图书借阅与事务/src/main/java/learn/c11/s05/借阅应用.java) | [借阅接口测试](05_图书借阅与事务/src/test/java/learn/c11/s05/借阅接口测试.java) |

## 自查任务

在 05 先借一本，再用同一读者重复请求。请求失败后读回图书，剩余本数应保持 1。找到异常从 Mapper 传出、事务回滚、生成 HTTP 响应的三处边界，再核对测试读取的借阅记录数。

在项目根目录运行 `sh 脚本/运行.sh 11`。只想运行某节时，在章号后加两位节号。
