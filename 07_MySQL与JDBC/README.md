# 07　MySQL与JDBC

[返回总目录](../README.md) · 概念与实践

## 先弄清表、SQL、数据库和 JDBC 的关系

关系型数据库把数据组织成表。列定义字段及类型，一行代表一条记录，主键负责唯一标识行。这里每行是一个批次。同名商品可以有多个批次，所以“茶有几行”和“茶有几件”的结果可能不同。

MySQL 是数据库管理系统。SQL 描述需要什么结果，优化器选择怎样访问行。JDBC 是 Java 调用数据库的标准 API，驱动负责同具体数据库通信。下面四节都用同一类小表，各自建表、插入数据，断开连接后临时表消失。

```text
Connection 打开会话，确定事务边界
  └─ PreparedStatement 绑定值并执行 SQL
       ├─ SELECT → ResultSet，先 next() 再按列取值
       └─ INSERT、UPDATE、DELETE → 受影响行数
```

前端筛选一个已有数组时，内存里已经有全部数据。SQL 可以在数据库里先过滤和聚合，只返回需要的结果。00 先看结果集，01 再看执行计划。02 观察同一连接内提交与回滚，03 集中看参数和批处理。初读时可把前面重复出现的 JDBC 代码当作执行器，最后再回来读。

默认 H2 内存库便于重跑。H2 的 MySQL 兼容模式不能复现 MySQL 优化器的全部选择。要对照两者，请按[总目录](../README.md)配置隔离练习库。主程序读取 USE_MYSQL，补充实验和单元测试仍用 H2。

参考 [JDBC Connection](https://docs.oracle.com/en/java/javase/17/docs/api/java.sql/java/sql/Connection.html) · [MySQL 8.4 事务](https://dev.mysql.com/doc/refman/8.4/en/commit.html)

## 先会读表，再写查询

前端拿到的通常是嵌套的 JSON，关系表把“每一行到底代表什么”固定了下来。下面的 lesson_items 一行代表一批库存。id 唯一识别批次，name 可以重复。若直接把 name 当主键，第二批茶就存不进来。

| id | name | qty |
| --- | --- | --- |
| 1 | tea | 3 |
| 2 | milk | 0 |
| 3 | tea | 5 |

另有一张商品目录，每个商品只占一行。两表按商品标识连接，商品和批次是一对多。实际系统常用稳定的商品编号连接，并用外键约束批次必须引用存在的商品。本章临时表只演示连接，不建立外键。商品目录里的 coffee 即使没有库存记录也应在列表上显示，试 [左连接实验](00_查询与聚合/src/main/java/learn/c07/s00/示例03_左连接与空行.java)。

### 手推一条查询

```sql
SELECT name, COUNT(*) AS batches, SUM(qty) AS units
FROM lesson_items
WHERE qty >= 0
GROUP BY name
HAVING SUM(qty) > 0
ORDER BY units DESC, name ASC
```

先按逻辑理解，实际执行计划允许优化。FROM 产生批次，WHERE 保留三行，GROUP BY 得到 milk 与 tea 两组，HAVING 在分组后排掉合计为 0 的 milk，最后剩一行 tea、2、8。若以后增加同总量的商品，第二个排序键决定它们谁在前。使用 LIMIT 分页之前应先想清楚唯一且稳定的排序规则。

### 从请求追到提交点

输入参数 → Java 校验 → 获取连接 → 绑定参数 → 数据库按计划定位记录 → 返回结果集或受影响行数 → 提交或回滚 → 关闭资源。读列表要问每行代表什么，写数据要问同一事务内哪些变化必须一起成功。第 11 章的 Mapper 和事务代理会接管其中几步。

[MySQL 8.4 JOIN](https://dev.mysql.com/doc/refman/8.4/en/join.html) · [EXPLAIN](https://dev.mysql.com/doc/refman/8.4/en/explain-output.html)

## 小节与源码

建议先打开主类，按注释跟进调用，再点进具体实验。只想检查一个结论时，直接运行对应测试。

| 小节讲义 | 先读源码 | 对照测试 |
| --- | --- | --- |
| [00_查询与聚合](00_查询与聚合/README.md) | [库存汇总](00_查询与聚合/src/main/java/learn/c07/s00/库存汇总.java) | [库存汇总测试](00_查询与聚合/src/test/java/learn/c07/s00/库存汇总测试.java) |
| [01_索引与执行计划](01_索引与执行计划/README.md) | [查询计划](01_索引与执行计划/src/main/java/learn/c07/s01/查询计划.java) | [查询计划测试](01_索引与执行计划/src/test/java/learn/c07/s01/查询计划测试.java) |
| [02_事务与回滚](02_事务与回滚/README.md) | [事务回滚](02_事务与回滚/src/main/java/learn/c07/s02/事务回滚.java) | [事务回滚测试](02_事务与回滚/src/test/java/learn/c07/s02/事务回滚测试.java) |
| [03_JDBC参数绑定](03_JDBC参数绑定/README.md) | [参数绑定](03_JDBC参数绑定/src/main/java/learn/c07/s03/参数绑定.java) | [参数绑定测试](03_JDBC参数绑定/src/test/java/learn/c07/s03/参数绑定测试.java) |

## 自查任务

从库存 3 开始，先在自动提交下扣减一次，再关掉自动提交扣一次并回滚。写下两次更新后的值和最终值。用 02 的自动提交示例核对为什么最后得到 2。

在项目根目录运行 `sh 脚本/运行.sh 07`。只想运行某节时，在章号后加两位节号。
