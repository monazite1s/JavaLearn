# 04　文件读写与反射

[返回总目录](../README.md) · 概念与实践

## 文件中的字节如何变成 Java 对象

从浏览器上传的文件，后端先看到字节。Path 表示路径，Files 执行实际的文件操作。InputStream 搬运字节，Reader 按字符编码把字节解成文本，处理大文件时要分块读取并及时关闭资源。

读 00 和 01 时对照浏览器里的 Uint8Array 和 TextDecoder。同一个“流”在 UTF-8 中占 3 字节，可能分两次到达。拿每一块单独解码会破坏字符边界。02 进一步把缓冲区当作带读写位置的容器，观察 flip 划出可读范围，compact 怎样把下一条记录的开头留下来。

03 可单独阅读。通过 Class 找到运行时注解，拿到 Method，再指定目标对象发起调用。框架也需要识别元数据和执行方法。这里用 JDK 拆开这些动作，Spring 容器的处理方式留到第 10 章。

## 从浏览器下载一段文本，服务器端在哪一层可能出错？

| 观察到的症状 | 先定位什么 | 一次有区分力的检查 |
| --- | --- | --- |
| 文件根本找不到 | 工作目录和路径解析 | 比较 toAbsolutePath 和实际文件位置 |
| 长度对，汉字乱码 | 编码与分片 | 比较原始字节是否一致，再把多次读取交给同一个解码器 |
| 第二条消息缺两个字节 | 字节缓冲区的读写边界 | 读完第一条后记下 position 和 limit，核对 compact 之后的位置 |
| 类已加载，框架仍找不到处理方法 | 反射查找和注解保留策略 | 先检查参数类型，再看异常来自查找还是方法内部 |

前端的 ArrayBuffer 让你接触原始二进制，TextDecoder 负责文本。Java 也要分清字节、字符和上层的数据格式。前两层都对了，仍可能把两条业务消息读成一条。反射这一节单独学，接到后面的 Spring 方法筛选和参数绑定。

[Java 17 java.io](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/io/package-summary.html) · [ByteBuffer](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/nio/ByteBuffer.html)

## 小节与源码

建议先打开主类，按注释跟进调用，再点进具体实验。只想检查一个结论时，直接运行对应测试。

| 小节讲义 | 先读源码 | 对照测试 |
| --- | --- | --- |
| [00_文件路径与编码](00_文件路径与编码/README.md) | [文件读写](00_文件路径与编码/src/main/java/learn/c04/s00/文件读写.java) | [文件读写测试](00_文件路径与编码/src/test/java/learn/c04/s00/文件读写测试.java) |
| [01_字节流与字符流](01_字节流与字符流/README.md) | [文本解码](01_字节流与字符流/src/main/java/learn/c04/s01/文本解码.java) | [文本解码测试](01_字节流与字符流/src/test/java/learn/c04/s01/文本解码测试.java) |
| [02_NIO缓冲区](02_NIO缓冲区/README.md) | [缓冲区读写](02_NIO缓冲区/src/main/java/learn/c04/s02/缓冲区读写.java) | [缓冲区读写测试](02_NIO缓冲区/src/test/java/learn/c04/s02/缓冲区读写测试.java) |
| [03_反射与注解](03_反射与注解/README.md) | [注解解析](03_反射与注解/src/main/java/learn/c04/s03/注解解析.java) | [注解解析测试](03_反射与注解/src/test/java/learn/c04/s03/注解解析测试.java) |

## 自查任务

给反射调用传错参数类型和传负课时分别会在哪里失败？先尝试按错误的类型查找方法，再用正确签名调用。前者找不到方法，后者应从包装异常的 cause 看到业务错误。

在项目根目录运行 `sh 脚本/运行.sh 04`。只想运行某节时，在章号后加两位节号。
