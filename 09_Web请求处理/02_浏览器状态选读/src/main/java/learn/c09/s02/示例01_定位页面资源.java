package learn.c09.s02;

import java.nio.charset.StandardCharsets;
import java.util.Objects;

// 09.02 / 01　根目录执行 sh 脚本/运行.sh 09 02 01。
// 对照主例 页面状态.java，这次只看“定位页面资源”。
public class 示例01_定位页面资源 {
    public static void main(String[] args) throws Exception {
        // Class.getResource 使用前导斜线时从类路径根查找。去掉斜线就会在当前类的包下找。
        // 浏览器请求的路径和这个资源地址是两个概念。
        // 从类路径读取页面，区分资源地址和浏览器中的网址。
        var resource = Objects.requireNonNull(页面状态.class.getResource("/点击计数器.html"));
        System.out.println("资源地址=" + resource);
        try (var input = resource.openStream()) {
            String html = new String(input.readAllBytes(), StandardCharsets.UTF_8);
            html.lines().map(String::strip).filter(line -> line.startsWith("<button")).forEach(System.out::println);
        }
        // 不带前导斜线时，按 Java 包名相对查找。
        System.out.println("按包查找=" + 页面状态.class.getResource("点击计数器.html"));
    }
}
