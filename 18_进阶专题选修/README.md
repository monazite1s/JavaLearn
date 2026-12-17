# 18 数据、网络与流程选修

[返回总目录](../README.md) · [上一章](../17_云原生选修/README.md)

**选修，待实现。** 五个专题相互独立，满足前置条件后任选。下列目录名尚未创建，Maven 不包含这些计划项。

| 计划目录 | 前置知识 | 实验目标与一手资料 |
| --- | --- | --- |
| `00_PostgreSQL关系数据库/` | 07.00–03、11.02 | 对照 MySQL 的事务隔离与执行计划，用 [PostgreSQL](https://www.postgresql.org/docs/) 复现并解释差异 |
| `01_MongoDB文档数据库/` | 07.00、11.01 | 在 [MongoDB](https://www.mongodb.com/docs/) 中设计订单文档，比较嵌入与引用 |
| `02_Elasticsearch搜索/` | 07.01、09.00、14.02 | 用 [Elasticsearch](https://www.elastic.co/docs/) 建商品索引，观察分词、同步延迟与重建 |
| `03_Netty网络编程/` | 04.02、05.02、09.00 | 用 [Netty](https://netty.io/wiki/) 编写长度前缀协议，验证拆包和粘包 |
| `04_工作流引擎/` | 07.02、11.02、14.02、15.05 | 用 [Flowable](https://www.flowable.com/open-source/docs/) 建审批流程，分别验证重复提交与补偿 |

实施时先核对 Java 17、框架和服务端兼容矩阵，再为所选小节固定版本。若某个框架需要更高版本 JDK，为该专题单独规划构建环境。
