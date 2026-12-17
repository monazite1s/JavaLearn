# 17 云原生选修

[返回总目录](../README.md) · [下一章](../18_进阶专题选修/README.md)

**选修，待实现。** 下表是将来的目录名与练习目标。目前只有路线说明，未建小节、未登记 Maven 模块。已有的单容器练习在 [08.04](../08_后端开发工具/04_Docker运行配置/README.md)。

| 计划目录 | 前置知识 | 完成时应该能验证的行为 |
| --- | --- | --- |
| `00_容器构建/` | 08.03、08.04、11.01 | 为 REST 服务构建多阶段镜像，非特权用户启动，传入配置，检查进程退出信号 |
| `01_Kubernetes部署/` | 上一节、15.01、16.00 | 在隔离命名空间创建 Deployment 和 Service，模拟探针失败并观察端点摘除 |
| `02_持续集成与交付/` | 08.02、12.02、上一节 | 编排测试、镜像构建和回滚演练，确认失败时阻止发布 |

动手前再依据本机运行环境和目标集群锁定镜像、Kubernetes 和客户端版本。登记计划不要求现在安装或开通云服务。

参考 [Docker 构建指南](https://docs.docker.com/build/) · [Kubernetes 基础教程](https://kubernetes.io/docs/tutorials/kubernetes-basics/) · [GitHub Actions 文档](https://docs.github.com/en/actions)
