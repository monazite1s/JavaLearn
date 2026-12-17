package learn.c11.s02;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.dao.DuplicateKeyException;

// 11.02 / 02　根目录执行 sh 脚本/运行.sh 11 02 02。
// 对照主例 图书映射.java，这次只看“数据库约束与行数”。
public class 示例02_数据库约束与行数 {
    public static void main(String[] args) throws Exception {
        // 重复主键时除了等异常，还要重新检查行数和旧标题。
        // 若错误实现改成覆盖写入，行数也许仍是 1，却不再是原来的 Java。两个观察量缺一不可。

        // 对照两个访问方式。JdbcTemplate 独立查总数，Mapper 按主键检查原有内容。
        try (var app = 图书映射.start()) {
            var mapper = 图书映射.prepare(app);
            var jdbc = app.getBean(JdbcTemplate.class);
            String count = "select count(*) from books";
            System.out.println("写入前=" + jdbc.queryForObject(count, Integer.class));
            try {
                mapper.insert(1, "替代书名");
            } catch (DuplicateKeyException expected) {
                System.out.println("数据库拒绝重复主键");
            }
            System.out.println("写入后=" + jdbc.queryForObject(count, Integer.class));
            System.out.println("原始书名=" + mapper.find(1));
        }
    }
}
