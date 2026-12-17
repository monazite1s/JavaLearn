package learn.c00.s01;

// 01　先看文件顶部的 package learn.c00.s01。src/main/java 是源码根，后面的 learn/c00/s01 对应包名。
// import 允许在源码中用 Arrays 代替 java.util.Arrays。它既不下载依赖，也不执行其他文件的顶层代码。
// java.lang 默认导入，因此 String 和 System 无需再写 import。
import java.util.Arrays;

// 02　项目根目录运行 sh 脚本/运行.sh 00 01。用 javac 编译时，公开顶层类名要与文件名“程序入口.java”一致。
// 完整类名是 learn.c00.s01.程序入口。文件里先定义类，启动时从 main 开始执行。
public class 程序入口 {
    // 03　字段属于每个实例。private 限定访问，final 要求赋值后不能换一个值。
    // 本例中 prefix 存在对象上，name 只属于一次调用，作用域不同。
    private final String prefix;

    // 04　构造器与类同名，没有返回类型。this.prefix 是当前对象的字段，右侧 prefix 是调用方传来的参数。
    // 去掉 this. 会让参数给自己赋值，final 字段没有初始化，编译器会在启动程序前报错。
    程序入口(String prefix) {
        this.prefix = prefix;
    }

    // 05　返回类型写在方法名前。这里省略访问修饰符，同一个包中的测试仍然能调用它。
    // 相比 TS 的 greet(name: string): string，Java 把两个类型都写在了对应名称的前面。
    String greet(String name) {
        return prefix + "，" + name;
    }

    // 06　JDK 17 常用入口。public 允许外部调用，static 说明无需先 new，void 表示不返回方法结果。
    // args 是程序参数，近似 Node 的 process.argv.slice(2)，不包含 java 路径与类名。
    public static void main(String[] args) {
        // 直接打印数组常见的是类型和标识信息。Arrays.toString 展示元素，便于观察实际传参。
        System.out.println(Arrays.toString(args));
        String name = args.length == 0 ? "Java" : args[0];

        // 07　在下一行打断点，单步进入构造器，再进入 greet。没有参数时输出“你好，Java”。
        // static 方法里没有当前实例 this。先创建 app 才能读到它的 prefix。
        程序入口 app = new 程序入口("你好");
        System.out.println(app.greet(name));
    }

    // 自测　在 IDEA 的程序参数填 TypeScript Java，会看到 [TypeScript, Java]。问候只用了第一个元素。
}
