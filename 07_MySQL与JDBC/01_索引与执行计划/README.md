# 索引与执行计划

> 源码导读 · [本章导航](../README.md) · [整条路线](../../README.md)

先打开 [查询计划.java](src/main/java/learn/c07/s01/查询计划.java)，再对照 [查询计划测试.java](src/test/java/learn/c07/s01/查询计划测试.java)。在项目根目录执行 `sh 脚本/运行.sh 07 01`。

**两个查询返回同一批茶，数据库找到它们的方式也一样吗？**

## 前置知识与核心概念

先理解主键与 WHERE 条件。当前只有三批货，编号 1 的茶数量恰好为 3，另外两批数量分别为 0 和 5。在这份数据中，查编号 1 和查数量 3 都只找到第一批。先验证结果，再比较数据库为达成结果选择了哪些访问路径。

主键索引支持按唯一标识定位。普通数量列默认没有单独索引，查询可能逐行比较。EXPLAIN 给出优化器的计划，能帮助判断可能用到哪个索引、预计检查多少行。实际查询仍然需要单独执行，才能验证返回了哪些记录。

## 有了索引，为什么优化器还可能扫全表？

想象数据按页存放。没有合适索引时，查 qty=3 可能需要逐行检查。InnoDB 常用的 B+ 树索引在内部页记录导航键，叶子页按键有序，先沿少量层级找到候选区间，再向后读符合条件的项。一次树查找可以排除很多不相关页。

本表有主键，InnoDB 的聚簇索引叶子保存行数据。给 qty 建普通二级索引后，叶子还带有主键。只查 id 和 qty 可能直接满足，若还需要 name，通常得用主键再查完整行，称为回表。命中太多记录时，反复回表未必划算，三行小表尤其不能用来证明性能。

看 EXPLAIN 时先确认 SQL 查对了批次，再看 possible_keys 候选、key 实际选择、type 访问方式、rows 估计检查量以及 Extra。估计值和实际返回行数不同。H2 只能帮你验证示例逻辑，判断 MySQL 计划应在 MySQL 核对。

若经常按商品名查库存范围，比较 `(name, qty)` 与 `(qty, name)`。前者先按名称排，同名内部再按件数排，适合先限定名称再按数量做范围查找。只给 qty 时，各商品里的候选分散，不能假设仍能直接定位同一个连续区间。每加一份索引，写入与存储也要承担维护成本。

[InnoDB 聚簇与二级索引](https://dev.mysql.com/doc/refman/8.4/en/innodb-index-types.html) · [执行计划列](https://dev.mysql.com/doc/refman/8.4/en/explain-output.html)

## 代码结构

打开 [查询计划.java](src/main/java/learn/c07/s01/查询计划.java)，select 返回两条固定语句之一。ids 用实际查询收集主键，plan 在原语句前加 EXPLAIN 并用列标签输出，indexQuantity 只改变临时表的索引。

[查询计划测试.java](src/test/java/learn/c07/s01/查询计划测试.java) 可单独运行。先预测每一步的值，再对照断言检查自己的判断。

## 独立实验

1. [示例01_主键约束.java](src/main/java/learn/c07/s01/示例01_主键约束.java)　同一编号能再写入一次吗？
2. [示例02_索引与重复值.java](src/main/java/learn/c07/s01/示例02_索引与重复值.java)　普通索引会阻止重复数量吗？

在 IDE 中分别运行两个类的 main，或从根目录执行以下命令。将类名换成第二个文件名（去掉 .java）即可运行下一例。

~~~sh
mvn -am -pl 07_MySQL与JDBC/01_索引与执行计划 compile exec:exec -Dlesson.main=learn.c07.s01.示例01_主键约束
~~~

## 运行步骤与预期结果

在项目根目录使用 JDK 17 和 Maven 执行

~~~sh
mvn -am -pl 07_MySQL与JDBC/01_索引与执行计划 test exec:exec
~~~

1. **对照返回值。** 两次结果都是 [1]。这是当前数据恰好相同，未来新增另一批三件的商品时，数量条件可能匹配多条。
2. **比较以下两条计划。** 在 H2 中第一条通常含 PRIMARY_KEY，第二条显示 tableScan。MySQL 可比较 type、possible_keys、key 和 rows。候选列表与最终采用的索引要分别看。

~~~sql
EXPLAIN SELECT * FROM lesson_items WHERE id = 1;
EXPLAIN SELECT * FROM lesson_items WHERE qty = 3;
~~~

3. **改变索引。** 建立 idx_lesson_qty 后再次执行第二条。当前 H2 版本会展示新索引，查询依旧返回 [1]。MySQL 也可能因表太小选择扫描，记录实际 key 的值。

## 易错点与反例

计划列出的行数是估算，不能直接推导耗时。对三条数据掐表，驱动和启动开销可能比访问记录更显著。索引还占空间，写入时也有维护成本。这里单独演示建索引，不和业务回滚实验混用。

## 递进练习

1. 把数量条件改为 5。提示：先在 setup 中定位第三批。验收时主键查询命中 [1]，数量查询命中 [3]。
2. 再插入 4 号商品，数量指定为 3。提示：比较建索引前后的主键集合。验收时都包含 1 和 4，不假设返回顺序。

[官方参考 · 索引与执行计划](https://dev.mysql.com/doc/refman/8.4/en/explain.html)

## MySQL 8.4 对照实验

默认由公共模块 练习数据库.open 创建独立 H2 内存库，启用 MySQL 模式。编号示例与测试始终使用 H2。综合案例可选用空白练习库、默认 InnoDB 和仅有创建临时表权限的账号。通过环境安全提供 MYSQL_USER、MYSQL_PASSWORD 和 MYSQL_URL（例如 jdbc:mysql://localhost:3306/practice），仅在综合案例的 Maven 命令前加 `USE_MYSQL=1 ` 切换。连接关闭时临时表消失，练习中的所有 SQL 都应在 setup 成功后的同一连接执行。
