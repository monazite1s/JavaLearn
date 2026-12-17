# 过滤与聚合

> 源码导读 · [本章导航](../README.md) · [整条路线](../../README.md)

先打开 [库存汇总.java](src/main/java/learn/c07/s00/库存汇总.java)，再对照 [库存汇总测试.java](src/test/java/learn/c07/s00/库存汇总测试.java)。在项目根目录执行 `sh 脚本/运行.sh 07 00`。

**库存表有三条记录，为什么按商品汇总后只有两行？**

## 前置知识与核心概念

先认识表、行和列，能读懂 Java 的循环。每条记录代表一批商品。主键 id 区分批次，name 表示品名，qty 表示该批库存。样本依次为茶 3 件、牛奶 0 件、茶 5 件。先把三行写在纸上，按批次画框，再按品名重新圈组。

WHERE 决定哪些明细参与计算，GROUP BY 按指定列将明细归组。COUNT(*) 数的是记录，SUM(qty) 数的是件数。无匹配明细时，单个总计查询中的 SUM 返回 SQL NULL。这里用 COALESCE 把缺失的总量处理为业务上的零。

## 查询返回一行、匹配一行和库存一件有什么区别？

先读 CREATE TABLE。id 是一批库存的主键，name 是商品名，qty 是这批的件数。相同名字可以出现两次。COUNT(*) 问有几行，SUM(qty) 问总共几件。按 name 分组后每一行的含义变成一个商品，不能再随意取某个批次的 id 当作整组编号。

把门槛设成 3，WHERE 接受批次 1 和 3，SUM 得到 8。设成 6 后没有任何明细，无 GROUP BY 的总计仍返回一行，但 SUM 是 SQL NULL。这里 COALESCE 把它转换成 0，产品若需要区分“没有批次”和“有一批零库存”，应同时返回行数。

SQL 里的 NULL 表示缺失，不能用 = NULL 去筛选，应写 IS NULL。COUNT(某列) 跳过那一列为 NULL 的行，COUNT(*) 仍计算它。这一区别在左连接需要展示没有匹配记录的商品时尤其重要。

## 代码结构

打开 [库存汇总.java](src/main/java/learn/c07/s00/库存汇总.java)，从 setup 的三条样本开始。query 绑定数量门槛，groups 遍历有序分组，edit 在同一个连接上执行增删改，每改一次就用查询重新验算。

[库存汇总测试.java](src/test/java/learn/c07/s00/库存汇总测试.java) 可单独运行。先预测每一步的值，再对照断言检查自己的判断。

## 独立实验

1. [示例01_排序与截取.java](src/main/java/learn/c07/s00/示例01_排序与截取.java)　按库存从多到少，前两名是谁？
2. [示例02_空值与零.java](src/main/java/learn/c07/s00/示例02_空值与零.java)　零行匹配时怎样区分空值和零？
3. [示例03_左连接与空行.java](src/main/java/learn/c07/s00/示例03_左连接与空行.java)　把筛选条件从 ON 移到 WHERE，为什么少了没有批次的商品？

从根目录运行 `sh 脚本/运行.sh 07 00 01`，末尾两位是实验号。也可以在 IDE 中直接运行对应的 main。下面用第一个实验演示如何从 Maven 指定入口。

~~~sh
mvn -am -pl 07_MySQL与JDBC/00_查询与聚合 compile exec:exec -Dlesson.main=learn.c07.s00.示例01_排序与截取
~~~

## 运行步骤与预期结果

在项目根目录使用 JDK 17 和 Maven 执行

~~~sh
mvn -am -pl 07_MySQL与JDBC/00_查询与聚合 test exec:exec
~~~

1. **先筛选。** 门槛为 3 时，批次 1 和 3 都入选，得到 8。改为 6 时没有一行满足条件，总计经过处理得到 0。
2. **再分组。** 输出 [milk:1/0, tea:2/8]。牛奶那一行的数量虽然为零，记录本身依然存在，所以行数为 1。两批茶被合并到同一行。
3. **追踪变更。** 新增第 4 批牛奶两件，库存从 8 变成 10。再把该批数量加一，总量到 11。最后按主键删除新批次，总量回到 8。测试还比较分组结果，防止删错一条恰好数量相同的记录。

## 继续实验　左连接与空行

[示例03_左连接与空行.java](src/main/java/learn/c07/s00/示例03_左连接与空行.java) · [左连接与空行测试.java](src/test/java/learn/c07/s00/左连接与空行测试.java)

从项目根目录运行 `sh 脚本/运行.sh 07 00 03`。

先在纸上把 coffee 的右表列全部补成 NULL。第一条查询得到 coffee、milk、tea 三组。前两组都是零件，批次数分别为 0、1。tea 有两批八件。第二条查询把条件移到 WHERE 后只剩 milk 与 tea。若改成 INNER JOIN，也不会保留没有匹配批次的 coffee。

练习把筛选改成严格大于零。放在 ON 时 milk 仍会以零个匹配批次出现，放在 WHERE 时 milk 和 coffee 都会消失。把筛选放在连接前还是连接后会改变统计口径。

[MySQL 8.4 JOIN](https://dev.mysql.com/doc/refman/8.4/en/join.html) · [聚合函数](https://dev.mysql.com/doc/refman/8.4/en/aggregate-functions.html)

## 易错点与反例

分组后要保留总数大于零的商品，应对聚合结果使用 HAVING。若先写 WHERE qty > 0，就会连参与 COUNT 的零库存明细也一起剔除。练习更新和删除前，先用相同条件查出目标主键。

## 递进练习

1. 给汇总增加 HAVING SUM(qty) > 0。提示：放在排序前。验收时只剩茶的两批八件。
2. 新增一批零库存的茶，再比较过滤前后。提示：同时查看行数和件数。验收时茶的件数均为 8，行数从 3 变为 2。

[官方参考 · 过滤与聚合](https://dev.mysql.com/doc/refman/8.4/en/aggregate-functions.html)

## MySQL 8.4 对照实验

默认由公共模块 练习数据库.open 创建独立 H2 内存库，启用 MySQL 模式。编号示例与测试始终使用 H2。综合案例可选用空白练习库、默认 InnoDB 和仅有创建临时表权限的账号。通过环境安全提供 MYSQL_USER、MYSQL_PASSWORD 和 MYSQL_URL（例如 jdbc:mysql://localhost:3306/practice），仅在综合案例的 Maven 命令前加 `USE_MYSQL=1 ` 切换。连接关闭时临时表消失，练习中的所有 SQL 都应在 setup 成功后的同一连接执行。
