package learn.c08.s01;

import java.io.*;
import java.net.URL;

// 08.01　如何确认 JVM 加载的字节码来自哪个目录，又以哪个版本为目标？
// 在项目根目录运行 sh 脚本/运行.sh 08 01。对应断言在 字节码定位测试.java。

// Maven 从源码到 JAR 做了哪些工作？
// 从前端项目类比，POM 同时写项目坐标、依赖和构建规则。
// groupId、artifactId、version 区分不同制品。
// 父 POM 让子项目继承设置，modules 控制一次构建要收集哪些项目，
// dependencyManagement 只管理声明依赖时使用的版本等信息，
// 不会把所有依赖自动加入每一节。
//
// 在默认生命周期里执行 package 会顺序经过编译、测试编译、单元测试和打包等阶段。
// Java 源码进入 target/classes，测试进入 target/test-classes。
// 普通 JAR 收录主类和主资源，默认不会把所有依赖、测试或启动类配置自动塞进去。
// clean 是另一条生命周期。

// Maven 的默认生命周期按阶段推进。
// compile 编译主代码，test 在测试代码编译后运行测试，package 继续生成归档。
// 主类一般进入 target/classes，测试类进入 target/test-classes。
// 普通 JAR 打包主输出目录，归档内按包名保留目录层级。
/** 源码编译后去了哪里，为什么同一个类可以从目录和 JAR 启动？ */
public class 字节码定位 {
    // 定位编译结果。第一行给出 learn/c08/s01/字节码定位.class。
    // 第二行通常是以 file 开头的本地地址，第三行是十六进制 cafebabe。在文件末尾的命令中对照两个输出目录。
    // 1. 普通类的二进制名称对应归档内的相对路径。
    static String entry(Class<?> type) {
        return type.getName().replace('.', '/') + ".class";
    }

    // 类加载器从类路径的各个入口查找 learn/c08/s01/字节码定位.class。
    // 目录和 JAR 都能提供这个相对位置。资源 URL 从 file 变成 jar 说明来源变化。
    // 文件头 cafebabe 只能说明格式符合预期，不能单凭它证明代码版本就是刚刚修改的那一份。
    // 生成并查看归档。以下方对照实验中的 package 命令打包。
    // 归档清单中应有 字节码定位.class，测试类只在测试输出目录出现。
    // 2. 从类路径根目录查找资源，保留协议，区分目录与归档。
    static URL locate(Class<?> type) throws IOException {
        URL url = type.getResource("/" + entry(type));
        if (url == null) throw new FileNotFoundException(entry(type));
        return url;
    }

    // 换来源再执行。最后一条命令只把归档加入类路径，再次运行同一入口。
    // 观察资源位置变成 jar 开头，感叹号后保留原有相对路径。文件头依然相同。
    // 3. 读取 class 文件头四字节，验证读到编译产物。
    static String magic(URL url) throws IOException {
        try (var input = new DataInputStream(url.openStream())) {
            return Integer.toHexString(input.readInt());
        }
    }

    public static void main(String[] args) throws Exception {
        System.out.println("实验1 相对路径=" + entry(字节码定位.class));
        URL source = locate(字节码定位.class);
        System.out.println("实验2 实际来源=" + source);
        System.out.println("实验3 文件头=" + magic(source));
    }

    // 这里使用 Bash 或 Zsh 的花括号展开。归档命令假设本节只有一个生成的 JAR。
    // 如果目录中有多个历史版本，请指定本次打包输出的实际文件。
    // 执行 java -jar 还需要清单中声明入口，本例直接给出完整类名。
    // 命令行对照实验。先运行文件顶部的课程命令，再从项目根目录执行下面的命令。
    //
    // module=08_后端开发工具/01_Maven构建与打包
    // ls "$module"/target/{classes,test-classes}/learn/c08/s01/
    // mvn -pl "$module" package
    // jar tf "$module"/target/*.jar | grep 'learn/c08/s01/'
    // java -cp "$module/target/*" learn.c08.s01.字节码定位

    // 自测　检查两个编号示例。可先对归档清单筛选 示例。验收时两个可执行示例都存在，字节码定位测试 不在其中。
}
