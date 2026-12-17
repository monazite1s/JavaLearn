package learn.c10.s02;

import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.core.env.MapPropertySource;
import java.util.Map;

// 10.02 / 02　根目录执行 sh 脚本/运行.sh 10 02 02。
// 对照主例 配置读取.java，这次只看“配置读取时机”。
public class 示例02_配置读取时机 {
    public static void main(String[] args) throws Exception {
        // 把“现在从 Environment 查询”与“读取已经创建的 Settings”分开。
        // 配置源后续改变时，两次读可能看到不同版本。

        // Bean 创建时读取配置并保存 5。之后修改属性源，重新查询环境得到 9，已经保存的字段不会跟着更新。
        // 刷新后替换配置，比较实时查值和已经构造好的记录。
        try (var context = new AnnotationConfigApplicationContext()) {
            var env = context.getEnvironment();
            String key = "lesson.page.size";
            env.getPropertySources().addFirst(new MapPropertySource("page", Map.of(key, "5")));
            context.register(配置读取.class);
            context.refresh();
            var settings = context.getBean(配置读取.Settings.class);
            env.getPropertySources().replace("page", new MapPropertySource("page", Map.of(key, "9")));
            System.out.println("当前环境=" + env.getProperty(key));
            System.out.println("创建时记录=" + settings.size());
        }
    }
}
