# 08　后端开发工具

[返回总目录](../README.md) · 概念与实践

## 遇到同一份代码在两处表现不一致，先查哪一层

| 要确定的事实 | 去哪里看 |
| --- | --- |
| 某条语句执行之前，变量到底是什么值 | IDEA 条件断点、异常断点和调用栈 |
| 刚才编辑的源码是否参与了运行 | Maven 的输出目录，类加载器读到的资源位置，字节码文件头 |
| 即将提交的是哪一版 | Git 的暂存区和工作区，两列状态要分开读 |
| 日志中的 ERROR 是级别还是正文 | 管道逐行读取，按字段筛选，留意末行和换行符 |
| 运行时读到了哪套配置 | 进程参数、环境变量、当前目录与 classpath |

各节先给出 JVM 中可复现的现象，再去对应工具核对。IDEA 的断点和 Docker 容器启动需要在相应环境操作。最后一节在宿主机上能确认配置的优先级，镜像是否可用需要另外构建并启动验证。

## 沿一份改动找到正在运行的版本

浏览器里调试时常先看 Source Map 和网络面板。后端也需要把编辑器里的文本、进程加载的字节码和最终输出对齐。把“刚刚已经改了”拆成下面几次能核实的动作。

| 问题 | 证据 | 最容易看错的地方 |
| --- | --- | --- |
| 这段代码真的执行了吗 | 断点、调用栈、参数 | 选错运行入口，或没有进入该分支 |
| 当前加载的是哪一份类 | 字节码资源 URL 和归档条目 | target/classes 的新文件与原 JAR 可同时存在 |
| 下一次提交会带走什么 | git diff --cached | 编辑之后仍可以保留旧的暂存快照 |
| 进程究竟处理了什么输入 | 标准输入、标准输出与退出状态 | 结果管道混入调试日志 |
| 镜像里的启动路径是什么 | 构建上下文、COPY、ENTRYPOINT | 宿主机能读到的文件未必被放进镜像 |

做一次定位练习。若程序打印旧结果，先在当前 main 下断点，查看 class 资源地址，再重新构建对应模块。若本机已更新而部署环境仍旧，才继续核对 Git 快照、镜像内容和启动配置。不要先清空所有缓存，否则会丢失“实际用了谁”的证据。

[标准目录](https://maven.apache.org/guides/introduction/introduction-to-the-standard-directory-layout.html) · [Git 状态](https://git-scm.com/docs/git-status) · [Dockerfile](https://docs.docker.com/reference/dockerfile/)

## 小节与源码

建议先打开主类，按注释跟进调用，再点进具体实验。只想检查一个结论时，直接运行对应测试。

| 小节讲义 | 先读源码 | 对照测试 |
| --- | --- | --- |
| [00_IDEA断点调试](00_IDEA断点调试/README.md) | [断点调试](00_IDEA断点调试/src/main/java/learn/c08/s00/断点调试.java) | [断点调试测试](00_IDEA断点调试/src/test/java/learn/c08/s00/断点调试测试.java) |
| [01_Maven构建与打包](01_Maven构建与打包/README.md) | [字节码定位](01_Maven构建与打包/src/main/java/learn/c08/s01/字节码定位.java) | [字节码定位测试](01_Maven构建与打包/src/test/java/learn/c08/s01/字节码定位测试.java) |
| [02_Git暂存区](02_Git暂存区/README.md) | [暂存区分析](02_Git暂存区/src/main/java/learn/c08/s02/暂存区分析.java) | [暂存区分析测试](02_Git暂存区/src/test/java/learn/c08/s02/暂存区分析测试.java) |
| [03_Linux管道](03_Linux管道/README.md) | [管道筛选](03_Linux管道/src/main/java/learn/c08/s03/管道筛选.java) | [管道筛选测试](03_Linux管道/src/test/java/learn/c08/s03/管道筛选测试.java) |
| [04_Docker运行配置](04_Docker运行配置/README.md) | [容器配置](04_Docker运行配置/src/main/java/learn/c08/s04/容器配置.java) | [容器配置测试](04_Docker运行配置/src/test/java/learn/c08/s04/容器配置测试.java) |

## 自查任务

只修改工作区文件，不重新暂存。解释为什么 git diff 与 git diff --cached 看到的内容不同。再用 02 的 AM 状态定位两份快照之间的差异。

在项目根目录运行 `sh 脚本/运行.sh 08`。只想运行某节时，在章号后加两位节号。
