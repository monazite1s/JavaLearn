package learn.c11.s05;

import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface 图书映射 {
    // 读 SQL 的列顺序与 record 的构造参数，一列对应一个参数。本例直接返回这三个公开字段。
    // 真实表若有不适合下发的内部字段，在服务边界另建响应对象，避免无意暴露。
    record Book(int id, String title, int available) {}

    // 单条查询无结果会返回 null。把它解释为哪一种业务错误，交给服务层。
    @Select("SELECT id, title, available FROM books WHERE id = #{id}")
    Book find(@Param("id") int id);

    // 把“还有余量”写进同一条 UPDATE。两个请求就算同时读过旧库存，也不能各自拿旧值覆盖新值。
    // 返回 1 表示改动一行，不能把它当作最新库存。返回 0 还需区分记录不存在和没有余量。
    @Update("UPDATE books SET available = available - 1 WHERE id = #{id} AND available > 0")
    int take(@Param("id") int id);

    // 参数由 MyBatis 绑定，读者名中的引号按数据传输。相同的 book_id 与 reader 组合会触发主键冲突。
    @Insert("INSERT INTO loans (book_id, reader) VALUES (#{id}, #{reader})")
    int insert(@Param("id") int id, @Param("reader") String reader);
}
