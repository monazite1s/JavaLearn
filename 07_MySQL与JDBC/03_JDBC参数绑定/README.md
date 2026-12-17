# JDBC 参数绑定

> 源码导读 · [本章导航](../README.md) · [整条路线](../../README.md)

先打开 [参数绑定.java](src/main/java/learn/c07/s03/参数绑定.java)，再对照 [参数绑定测试.java](src/test/java/learn/c07/s03/参数绑定测试.java)。在项目根目录执行 `sh 脚本/运行.sh 07 03`。

**如何把带单引号的商品名和库存下限一起交给数据库？**

## 前置知识与核心概念

先会写带 WHERE 的查询，并知道 Java 字符串与 SQL 字符串各有自己的语法。仓库里同一种商品可能分多批存放。现在要做两个接口，一个告诉你有多少批，另一个按名称和最低数量列出可用的批次编号。

PreparedStatement 先描述语句结构，再按占位符顺序提供具体数据。占位符从 1 开始，setString 和 setInt 让驱动知道参数类型。executeQuery 返回可逐行读取的结果集，executeUpdate 则返回影响行数。两种返回值代表的业务含义不同。

## JDBC 在 Java 与数据库之间具体传递什么？

JDBC 给 Java 一套统一的数据库接口，具体驱动负责和目标数据库通信。Connection 管会话和事务，PreparedStatement 表达 SQL 骨架及参数，ResultSet 是逐行向前读取结果的游标。外层资源仍在使用时才能继续从内层读取，try 括号会按相反顺序关闭资源。

prepareStatement 写明条件，setString(1, value) 把文本放入第一个参数，编号从 1 开始。值里有单引号也交给驱动处理。问号只代表数据值，不能用它绑定表名或排序方向。若前端选择排序字段，应从允许的选项映射到固定 SQL。

executeQuery 后游标在第一行之前，必须先 next。COUNT 查询没有匹配项也会给出 0，普通列表查询却可能第一次 next 就返回 false。整数列允许 NULL 时，getInt 可能也给 0，应紧接着检查 wasNull 或按支持的类型读取可空包装值。写操作另看受影响行数。

## 代码结构

打开 [参数绑定.java](src/main/java/learn/c07/s03/参数绑定.java)，query 读取一行聚合值。batches 绑定两个不同类型的参数，用 while 遍历结果。add 接收三个参数并返回写入行数。留意 try 的嵌套顺序，结果集用完先关闭，然后释放语句，最后才关闭连接。

[参数绑定测试.java](src/test/java/learn/c07/s03/参数绑定测试.java) 可单独运行。先预测每一步的值，再对照断言检查自己的判断。

## 独立实验

1. [示例01_重复绑定.java](src/main/java/learn/c07/s03/示例01_重复绑定.java)　复用一份预编译语句时哪些参数要重新设置？
2. [示例02_批量写入.java](src/main/java/learn/c07/s03/示例02_批量写入.java)　如何积累两次参数再一起提交执行？

在 IDE 中分别运行两个类的 main，或从根目录执行以下命令。将类名换成第二个文件名（去掉 .java）即可运行下一例。

~~~sh
mvn -am -pl 07_MySQL与JDBC/03_JDBC参数绑定 compile exec:exec -Dlesson.main=learn.c07.s03.示例01_重复绑定
~~~

## 运行步骤与预期结果

在项目根目录使用 JDK 17 和 Maven 执行

~~~sh
mvn -am -pl 07_MySQL与JDBC/03_JDBC参数绑定 test exec:exec
~~~

1. **数批次。** 绑定 tea 后得到 2。这里统计的是名称符合的记录数，与两批茶共有八件商品是两个问题。
2. **查编号。** 第一处问号绑定名称，第二处绑定下限。下限 3 时两批都满足，返回 [1, 3]。改成 4 后，第一批只有三件被排除，只剩 [3]。ORDER BY 保证测试能按顺序比较。
3. **读回特殊字符。** O'Brien 初始为零批。以编号 4 写入两件，影响一行。再用完全相同的名称查询，返回 [4]。单引号是数据的一部分，Java 代码无需给它添加 SQL 转义。

## 易错点与反例

把问号包在 SQL 单引号里会让它成为普通字符。表名、排序字段属于语句结构，也不能像数据值一样随意绑定。还要区分空结果与零计数，明细无匹配时第一次 next 就是 false，总计查询依旧返回一行。

## 递进练习

1. 查询牛奶的零库存批次。提示：分别绑定 0 和 1。验收时前者返回 [2]，后者为空列表。
2. 增加库存上限参数并保留主键排序。提示：第三个问号绑定上限。验收时茶在闭区间 3 到 4 返回 [1]，5 到 5 返回 [3]。

[官方参考 · JDBC 参数绑定](https://dev.mysql.com/doc/refman/8.4/en/sql-prepared-statements.html)

## MySQL 8.4 对照实验

默认由公共模块 练习数据库.open 创建独立 H2 内存库，启用 MySQL 模式。编号示例与测试始终使用 H2。综合案例可选用空白练习库、默认 InnoDB 和仅有创建临时表权限的账号。通过环境安全提供 MYSQL_USER、MYSQL_PASSWORD 和 MYSQL_URL（例如 jdbc:mysql://localhost:3306/practice），仅在综合案例的 Maven 命令前加 `USE_MYSQL=1 ` 切换。连接关闭时临时表消失，练习中的所有 SQL 都应在 setup 成功后的同一连接执行。
