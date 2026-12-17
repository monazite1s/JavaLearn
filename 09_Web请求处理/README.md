# 09　Web请求处理

[返回总目录](../README.md) · 概念与实践

## 跟踪一次从 fetch 到 Java 的请求

浏览器访问 /hello?name=Ada 时，路径是 /hello，查询串是 name=Ada。服务器需要先根据路径选择处理程序，再取参数和执行业务逻辑，最后把状态、响应头和正文写回去。前端要分别检查 HTTP 状态和响应内容。

| 看哪里 | 能定位的差异 |
| --- | --- |
| 00 的 JDK HttpServer | 路径与查询串分别是什么，为什么 7 个 UTF-16 代码单元对应 13 个 UTF-8 字节 |
| 01 的 Servlet 容器 | 容器先按映射选中 Servlet，再调用 doGet。路径未命中与姓名为空分别返回 404 和 400 |
| 02 的 HTML 资源，选读 | 服务端发回初始文本，浏览器执行脚本后才有页面内状态 |

各实验都在回环地址上临时启动服务。main 在同一个进程里发请求、输出结果并关闭服务。想观察完整的前后端联调，可在第 11 章使用长时间运行的模式。

## 从 Network 面板逆向追踪一次失败

浏览器把一次请求拆成方法、目标地址、请求头和可选的请求体。服务端先根据路径与方法选择处理入口，入口再解释参数。响应带回状态、响应头和可能的正文。把服务端调试点放到对的位置，可以少走很多弯路。

```text
GET /hello?name=A%2BB%26C HTTP/1.1
Host: 127.0.0.1

路径 /hello  →  匹配 Servlet  →  进入 doGet
查询串 name=A%2BB%26C  →  解析 name  →  取到 A+B&C
正文 Hello A+B&C  →  按 UTF-8 写出  →  客户端按媒体类型处理
```

上面只展示关键字段。实际示例使用动态端口，Host 还应包含端口。09.00 用 JDK 的 HttpServer，09.01 用嵌入式 Tomcat，两者各自创建服务，不能把两个示例的路径放到同一个端口里试。

| 浏览器表现 | 先做哪一步 |
| --- | --- |
| 连接失败，根本没有 HTTP 状态 | 确认服务进程、地址、端口与存活时间 |
| 收到了 404 | 对照实际映射，看 doGet 有没有机会开始 |
| 收到了 400 | 确认进入入口后是哪一步拒绝输入 |
| 状态 200 却解析失败 | 对照 Content-Type 与原始正文，别把纯文本交给 JSON 解析 |

`fetch` 收到常见的 400 或 404 仍可正常得到 Response，应检查 status 或 ok。浏览器的跨域策略还可能限制脚本读取响应，Java HttpClient 的回环测试不能替你验证浏览器跨域配置。

[HTTP 语义](https://www.rfc-editor.org/rfc/rfc9110) · [Fetch](https://fetch.spec.whatwg.org/) · [Jakarta Servlet](https://jakarta.ee/specifications/servlet/)

## 小节与源码

建议先打开主类，按注释跟进调用，再点进具体实验。只想检查一个结论时，直接运行对应测试。

| 小节讲义 | 先读源码 | 对照测试 |
| --- | --- | --- |
| [00_HTTP请求与响应](00_HTTP请求与响应/README.md) | [请求与响应](00_HTTP请求与响应/src/main/java/learn/c09/s00/请求与响应.java) | [请求与响应测试](00_HTTP请求与响应/src/test/java/learn/c09/s00/请求与响应测试.java) |
| [01_Servlet与参数解析](01_Servlet与参数解析/README.md) | [请求参数](01_Servlet与参数解析/src/main/java/learn/c09/s01/请求参数.java) | [请求参数测试](01_Servlet与参数解析/src/test/java/learn/c09/s01/请求参数测试.java) |
| [02_浏览器状态选读](02_浏览器状态选读/README.md) | [页面状态](02_浏览器状态选读/src/main/java/learn/c09/s02/页面状态.java) | [页面状态测试](02_浏览器状态选读/src/test/java/learn/c09/s02/页面状态测试.java) |

## 自查任务

分别请求 /hello?name= 和 /hello/?name=。先在 doGet 打断点，预测哪一次根本进不了参数校验。再用编码后的 A+B 作为姓名，观察字面加号能否保留。

在项目根目录运行 `sh 脚本/运行.sh 09`。只想运行某节时，在章号后加两位节号。

整章运行会跳过选读的 02 节。需要时用 `sh 脚本/运行.sh 09 02` 单独运行。根 Maven 全量构建仍包含选读小节。
