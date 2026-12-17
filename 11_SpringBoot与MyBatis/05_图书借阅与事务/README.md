# 11.05　跟一次借阅请求，看两条 SQL 怎样一起生效

[返回本章](../README.md) · [下一章　自动化测试](../../12_自动化测试/README.md)

先读完 [图书接口](../01_REST接口与状态码/README.md)、[MyBatis](../02_MyBatis数据访问/README.md)、[字段校验](../03_参数校验与异常处理/README.md)。不熟悉事务与代理时，分别回查 [07.02](../../07_MySQL与JDBC/02_事务与回滚/README.md) 和 [10.01](../../10_Spring核心/01_AOP与方法代理/README.md)。

一本书有两份可借。Ada 连点两次借阅，同一读者只能借一份。第二次请求会失败，关键在于**失败以后还有几份可借**。服务只绑定本机地址。数据存放在本进程的 H2 内存库，重启回到两份，练习不连接现有 MySQL。

## 同一个 409，怎样确认服务真的守住了库存？

追一条成功请求。路径给出书号，正文给出读者。接口先完成类型转换与校验，服务进入事务，映射层用 available > 0 限制扣减，再用书号和读者写借阅记录。把余额检查合进 UPDATE，能防止两个请求都拿旧的查询结果当成预留。

再让 Ada 请求一次。初始 2，经第一次提交剩 1。第二次 UPDATE 暂时改为 0，INSERT 才因同一读者与书号的组合已存在而失败。异常穿过事务代理，数据库撤销这次未提交的扣减。接口把失败翻译为 409，重新查询应仍为 1。

这里有两种容易混淆的重复。一份 JSON 里写了两次 reader，属于单次请求读取问题。两份相同请求都合法，属于数据库业务约束问题。后者的测试至少核对响应、可借数量和借阅记录数。如果在事务内捕获错误后正常返回，还要重新检查回滚条件。

### 先判定是哪一个边界拒绝了请求

| 输入 | 已经过哪些处理 | 最有价值的断点 |
| --- | --- | --- |
| 非数字书号 | 路由匹配，路径变量无法转型 | 方法入口不会命中 |
| 空白读者 | 已经绑定请求对象，字段校验失败 | 校验异常的处理方法 |
| 成功借阅 | 扣减一行，写入一行 | service 内两次 Mapper 调用之间 |
| 还有余量时重复借阅 | 先扣再遇到重复键 | 记录插入失败处，以及请求结束后的独立查询 |
| 最后一本已借走 | 条件更新影响零行 | 检查更新行数的分支 |

这些条件可能同时成立。判断返回哪种错误必须按真实执行顺序推演。

## 先运行，再跟请求逐层读

```sh
sh 脚本/运行.sh 11 05
```

运行 JUnit 后，主程序会自动发四次请求并关闭服务。JSON 字段顺序不影响结果。

| 请求 | 预期结果 | 在哪一行停下 |
| --- | --- | --- |
| GET /books/1 | 200，available 为 2 | [借阅应用](src/main/java/learn/c11/s05/借阅应用.java) 的 main，再看 [schema.sql](src/main/resources/schema.sql) 的初始行 |
| POST /books/1/loans，读者 Ada | 201，available 为 1 | [图书接口](src/main/java/learn/c11/s05/图书接口.java) 的 borrow，观察路径和 JSON 怎样变成两个参数 |
| 再发一次相同请求 | 409，ALREADY_BORROWED | [借阅服务](src/main/java/learn/c11/s05/借阅服务.java) 的 insert 调用，核对 [图书映射](src/main/java/learn/c11/s05/图书映射.java) 的 SQL |
| GET /books/1 | 200，available 仍为 1 | [借阅接口测试](src/test/java/learn/c11/s05/借阅接口测试.java) 的成功与回滚，同时核对借阅表只有一行 |

第一条 UPDATE 只在有可借副本时执行，返回的是受影响的行数。第二条 INSERT 用书号和读者名组成的主键约束重复借阅。第二次请求先将余量从 1 改到 0，再因主键冲突失败。运行时异常离开事务方法，Spring 代理回滚该次更新，控制器随后把异常转为 409。

在副本里去掉 `@Transactional` 再执行同样的测试，第二次仍会返回 409，但最后一次 GET 的 available 变成了 0。这说明只测错误码会漏掉部分写入。对照测试还应看到仅剩一本时，两位读者同时申请只能有一位成功。该测试验证当前数据库下的这个场景，不能代表分布式并发压测。

## 用前端熟悉的 fetch 自己联调

在一个终端执行下面的命令，将示例设置为持续监听。端口占用时两处一起改。验证完按 Ctrl+C 关闭。自动回归时不设置这个环境变量。

```sh
LIBRARY_PORT=18085 sh 脚本/运行.sh 11 05
```

在支持 fetch 和顶层 await 的 Node.js 终端执行下面的代码。不同源浏览器页面还会涉及 CORS，本例没有开放跨域。

```js
const url = 'http://127.0.0.1:18085/books/1'
for (const reader of [null, 'Ada', 'Ada', 'Lin', 'Bao', null]) {
  const response = reader === null ? await fetch(url) : await fetch(url + '/loans', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ reader })
  })
  console.log(response.status, await response.json())
}
```

全新启动时依次得到 200、201、409、201、409、200。第二个 409 表示 NO_COPIES。没有可借副本时条件更新先失败，所以此时重复读者也会先看到 NO_COPIES。服务端有状态，重复执行前先重启。

**练习**　把姓名换成空白和含引号的文本，检查 400 是否在进入事务之前返回。再改成不存在的书号，核对 404 与借阅行数。这里允许客户端提供姓名便于练习，生产环境需要从认证身份获取读者编号。当前表只表达正在借阅的记录，未实现归还、历史、认证和持久化部署。

[小节依赖](pom.xml) 由根 POM 管理版本。Web MVC 负责 HTTP，Validation 负责字段校验，MyBatis 连接 Spring 管理的事务，H2 执行实际 SQL。[本地配置](src/main/resources/application.properties) 无外部凭据。

资料见 [Spring 事务回滚](https://docs.spring.io/spring-framework/reference/data-access/transaction/declarative/rolling-back.html) · [MyBatis-Spring 事务](https://mybatis.org/spring/transactions.html) · [MyBatis Starter](https://mybatis.org/spring-boot-starter/mybatis-spring-boot-autoconfigure/) · [Spring Boot 数据库初始化](https://docs.spring.io/spring-boot/how-to/data-initialization.html)
