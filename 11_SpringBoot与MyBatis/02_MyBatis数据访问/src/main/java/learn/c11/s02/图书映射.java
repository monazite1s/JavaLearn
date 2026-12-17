package learn.c11.s02;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.apache.ibatis.annotations.*;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.jdbc.core.JdbcTemplate;

// 11.02　只写了一个 Mapper 接口，谁负责执行 SQL 和绑定带引号的书名？
// 在项目根目录运行 sh 脚本/运行.sh 11 02。对应断言在 图书映射测试.java。

// 没有写实现类，mapper.find 为什么能执行 SQL？
// @Mapper 接口被注册为容器中的代理对象。
// 调用 find 时，代理根据接口和方法定位已登记的语句，解析参数、执行 JDBC 操作，
// 再把结果映射为声明的返回类型。断点从接口跳进框架是正常现象。
// 要定位数据问题，先把方法参数、SQL 和查询结果对齐。

@SpringBootApplication
public class 图书映射 {
    static ConfigurableApplicationContext start() {
        // 固定为每次新建的 H2 内存库，避免误用终端中的外部数据源。
        return SpringApplication.run(图书映射.class,
                "--spring.datasource.url=jdbc:h2:mem:books_" + java.util.UUID.randomUUID(),
                "--spring.datasource.driver-class-name=org.h2.Driver");
    }

    // prepare 从容器取得 JdbcTemplate，用它执行建表语句。
    // id 是主键，因此一行只能拥有一个确定的编号，两个不同的行也不能拥有相同编号。
    // 随后取得 BookMapper，先插入编号一的 Java。此时表里恰好有一条数据。
    // 重复调用 prepare 会尝试再次建表，所以在同一个上下文中只初始化一次。
    static BookMapper prepare(ConfigurableApplicationContext context) {
        // 表结构只创建一次，随后所有读写都交给 Mapper。
        var jdbc = context.getBean(JdbcTemplate.class);
        jdbc.execute("create table books (id int primary key, title varchar(80))");
        var mapper = context.getBean(BookMapper.class);
        mapper.insert(1, "Java");
        return mapper;
    }

    // 找到带 @Mapper 的接口。扫描器登记它，运行时容器提供代理实现。调用 find(1) 时，
    // 代理根据方法上的 @Select 找到语句，再根据 @Param 把传入值绑定到对应占位符。
    // 这里只选一列，返回类型为 String。查到一行就得到标题，没有记录就得到 null。
    // 本例标题都非空，实际表若允许空标题，就不能只用这个返回值推断行是否存在。
    // 静态嵌套接口可被 Mapper 扫描器独立发现。
    @Mapper
    public interface BookMapper {
        // @Param("id") 给入参一个 SQL 可识别的名字。#{id} 会成为预处理的绑定位置。
        // 标题 Ada's book 的单引号属于值，驱动会按值处理。
        // 文本替换会把内容拼进语句结构，不能直接拿用户输入去替换列名或排序规则。
        // 参数单独绑定，书名中的单引号属于数据。
        @Insert("insert into books(id,title) values(#{id},#{title})")
        int insert(@Param("id") int id, @Param("title") String title);

        // 返回类型是单个 String。结果为零行时这里可能得到 null，
        // 若查询意外匹配多行也不能随意拿第一条。主键条件保证至多匹配一行。
        @Select("select title from books where id=#{id}")
        String find(@Param("id") int id);
    }

    public static void main(String[] args) throws Exception {
        try (var context = start()) {
            // 先看 prepare，建好临时练习表并插入编号 1。查 2 时没有那行，单值查询得到 null。
            // 插入 2 时返回的整数是受影响行数，书名要重新查询。再次插入 1 则会触发主键约束。
            // 读回原值能检查失败的写入有没有意外覆盖它。
            var mapper = prepare(context);
            System.out.printf("实验 初始数据 1=%s，2=%s%n", mapper.find(1), mapper.find(2));

            // insert 的返回值是受影响的行数。
            // 把编号二和带单引号的书名分别绑定到 #{id} 和 #{title}，数据库会把书名整体当成参数。
            // 若改用字符串拼接，书名里的单引号就可能破坏语句结构。
            // 也别给占位符再套上一层单引号，这会把参数位置误写成字面文本。
            int inserted = mapper.insert(2, "Ada's book");
            System.out.printf("实验 新增行数=%d，读回=%s%n", inserted, mapper.find(2));

            try {
                mapper.insert(1, "duplicate");
            } catch (org.springframework.dao.DuplicateKeyException expected) {
                // 冲突后再次读取，检查第一次写入的数据是否仍在。
                System.out.println("实验 主键冲突后读回=" + mapper.find(1));
            }
        }
    }

    // 自测　插入编号九十九、标题为「Java 入门」的记录。验证插入前查不到，插入后原样读回，插入返回 1。
}
