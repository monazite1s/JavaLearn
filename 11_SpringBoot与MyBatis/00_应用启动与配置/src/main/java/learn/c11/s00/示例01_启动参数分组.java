package learn.c11.s00;

import org.springframework.boot.DefaultApplicationArguments;

// 11.00 / 01　根目录执行 sh 脚本/运行.sh 11 00 01。
// 对照主例 应用启动.java，这次只看“启动参数分组”。
public class 示例01_启动参数分组 {
    public static void main(String[] args) throws Exception {
        // 把命令行拆成带前缀的选项和单独的值。若直接取 args[0]，选项写在最前时会把配置名当成业务输入。

        // Spring Boot 的 DefaultApplicationArguments 按参数形式分组。
        // 两个 --lang 选项可一起取出，Ada 和 Lin 仍按原顺序留在位置参数中。
        // 对照原始数组，把选项和位置参数分开。
        var input = new DefaultApplicationArguments("--lang=zh", "Ada", "--lang=en", "Lin");
        System.out.println("原始参数=" + java.util.Arrays.toString(input.getSourceArgs()));
        System.out.println("语言选项=" + input.getOptionValues("lang"));
        System.out.println("位置参数=" + input.getNonOptionArgs());
        for (String name : input.getNonOptionArgs()) {
            System.out.println(应用启动.greet(name));
        }
    }
}
