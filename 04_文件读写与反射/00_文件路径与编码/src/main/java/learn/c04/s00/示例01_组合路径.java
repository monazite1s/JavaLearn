package learn.c04.s00;

import java.io.IOException;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.util.List;
import static learn.c04.s00.文件读写.*;

// 04.00 / 01　根目录执行 sh 脚本/运行.sh 04 00 01。
// 本节的共用定义在 文件读写.java。按住 Ctrl 或 ⌘ 点击用到的类型可以查看实现。
public class 示例01_组合路径 {
    public static void main(String[] args) throws IOException {
        // 先问每次 resolve 的右侧是不是绝对路径。
        // 若右侧已经是绝对路径，就不会再把它拼到 base 后面。
        // normalize 只能化简路径片段，不能证明文件存在。

        // resolve 接上路径片段。draft 后面的两个点表示上一级。
        // normalize 在路径表示上消去这对片段，不需要真的建立 draft 目录。
        // 它不会访问磁盘解析符号链接，因此不能把这种整理当成文件真实位置的证明。
        // 01 操作 Path 只计算路径，尚未创建目录或文件。
        Path base = Path.of("notes");
        Path path = base.resolve("draft").resolve("..").resolve("fruit.txt");
        System.out.println("01 文件名=" + path.getFileName());
        System.out.println("01 规范化后父目录=" + path.normalize().getParent());
        System.out.println("01 是否绝对路径=" + path.isAbsolute());
    }
}
