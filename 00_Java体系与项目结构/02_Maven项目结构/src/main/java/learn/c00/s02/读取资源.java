package learn.c00.s02;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/**
 * 00.02　为什么源文件、配置和测试不放在同一个目录？
 * 在根目录执行 sh 脚本/运行.sh 00 02，再展开本节 target 目录，对照下面的路径。
 *
 * pom.xml                         本节构建说明，继承章 POM，章 POM 再继承根 POM
 * src/main/java/learn/c00/s02/    编译成 target/classes/learn/c00/s02/ 下的字节码
 * src/main/resources/课程.txt      复制到 target/classes/课程.txt，进入普通主 JAR
 * src/test/java/learn/c00/s02/    编译到 target/test-classes/learn/c00/s02/
 * src/test/resources/测试输入.txt   复制到 target/test-classes/，测试可见，主 JAR 不包含
 *
 * 这个结构由 Maven 约定。编译好的 Java 程序可以从目录或 JAR 启动，不要求旁边还放着 src。
 */
public class 读取资源 {
    public static void main(String[] args) throws IOException {
        // 01　开头的 / 从类路径根开始找。去掉它则从此类的包 learn/c00/s02 开始找。
        // 这里不是操作系统根目录。不要把本机绝对路径或 src/main/resources 拼进资源名。
        System.out.println(read("/课程.txt"));

        // 02　用同一个类先从 target/classes 再从 JAR 启动，观察协议从 file 变成 jar。
        // JAR 内部的条目不一定有对应的独立磁盘文件，按流读取两种情况下都适用。
        System.out.println(读取资源.class.getResource("/课程.txt"));
    }

    static String read(String path) throws IOException {
        // 03　try 头部声明的资源在离开作用域时自动关闭，包括读取时出现异常的情况。
        // 声明 throws 表示把受检异常交给调用者，调用者要么捕获，要么继续声明。
        try (InputStream in = 读取资源.class.getResourceAsStream(path)) {
            // 查不到资源会得到 null。保留路径并抛明确异常，比稍后在 readAllBytes 处发生空指针容易定位。
            if (in == null) throw new FileNotFoundException(path);

            // 04　示例文本很小，可以整份读取。显式用 UTF-8 解码，再去掉结尾换行。
            // 大文件这样读会占用大量堆内存，第 04 章再练分块读取。
            return new String(in.readAllBytes(), StandardCharsets.UTF_8).strip();
        }
    }
}
