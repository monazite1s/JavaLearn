package learn.c00.s00;

import java.sql.Connection;
import javax.tools.ToolProvider;

/**
 * 00.00　打开一个 Java 项目，电脑里到底需要哪些东西？
 * 项目根目录执行 sh 脚本/运行.sh 00 00，或者在 IDEA 中运行下面的 main。
 *
 * 01　先把语言、平台、工具分开。
 * Java 语言规定怎么写 class、方法和类型。Java SE 规定通用平台具备哪些能力，例如字符串和 JDBC。
 * JDK 是开发工具包，含 javac 编译器、java 启动器和运行程序所需的库等。OpenJDK 是开源实现项目。
 * JRE 指运行环境。用完整 JDK 17 开发通常无需另装一套 JRE。
 *
 * 02　再看执行过程。
 * javac 把 .java 编译成 .class。java 启动 JVM（Java 虚拟机），加载类并调用 main。
 * JVM 运行字节码，可解释执行，也可把热点代码编译为本机指令。Maven 能组织这些步骤。
 * 对照前端，想成“先构建，再运行”有帮助，但 .class 不是一份可以直接交给 Node 的 JS 文件。
 *
 * 03　从标准库到企业框架。
 * Servlet 在 Jakarta EE（原 Java EE 的后继）中定义。这一节用的 String 和 Connection 属于 Java SE。
 * Spring 用容器管理对象，Spring Boot 帮忙配置应用，MyBatis 处理 SQL 映射。这里一项也没引入。
 * 所以下面的 Connection 只用来看类型，运行此类无需启动 MySQL。
 *
 * 看看左边的项目树，试着从这里反查它的路径。
 * package 写的是 learn.c00.s00，源码根 src/main/java 下对应 learn/c00/s00 三层目录。
 * 公开类叫认识Java，文件名就叫认识Java.java。Maven 将字节码写入 target/classes 下的同名包。
 * src/test/java 中的认识Java测试.java 验证下面的结论。资源目录和打包方式请接着读 00.02。
 */
public class 认识Java {
    public static void main(String[] args) {
        // 04　类似在 Node 中查看 process.version。这是当前进程真正使用的运行环境。
        // 分别从 IDEA 和终端运行，再与 mvn -v 对照。若版本不同，先核对项目 SDK、Maven 运行 JDK 和 JAVA_HOME。
        System.out.println("Java 版本 = " + System.getProperty("java.version"));
        System.out.println("运行时目录 = " + System.getProperty("java.home"));
        System.out.println("虚拟机 = " + System.getProperty("java.vm.name"));

        // 05　能运行已有的字节码，不一定能在这个进程内再编译源文件。
        // 这个探针检查系统编译器 API。终端键入 javac 时能找到哪个文件，还取决于 PATH。
        boolean compiler = ToolProvider.getSystemJavaCompiler() != null;
        System.out.println("有系统编译器 = " + compiler);

        // 06　Java 9 开始引入模块系统。这里问的是类归哪一个 Java 模块管理。
        // 先预测三个结果。为什么当前小节明明有 pom.xml，第三次却打印“未命名”？
        System.out.println("String → " + moduleOf(String.class));
        System.out.println("Connection → " + moduleOf(Connection.class));
        System.out.println("认识Java → " + moduleOf(认识Java.class));
    }

    static String moduleOf(Class<?> type) {
        // String.class 是运行时表示这个类型的对象。Class<?> 接受任意这类对象，不需要先创建实例。
        // 在这里打断点。前两次会看到 java.base、java.sql。本项目走 classpath，应用类落在未命名模块。
        // Maven 模块由 POM 组织构建，和这个 Java 模块并不一一对应。
        Module module = type.getModule();
        return module.isNamed() ? module.getName() : "未命名";
    }
}
