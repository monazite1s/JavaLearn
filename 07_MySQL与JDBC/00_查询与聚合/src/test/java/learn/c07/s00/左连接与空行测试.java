package learn.c07.s00;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import learn.common.练习数据库;
import java.util.List;
import learn.c07.s00.示例03_左连接与空行.Row;

class 左连接与空行测试 {
    @Test void 没有批次和批次数量为零必须区分() throws Exception {
        try (var db = 练习数据库.open(false)) {
            示例03_左连接与空行.setup(db);
            var complete = 示例03_左连接与空行.report(db,false);
            assertEquals(List.of(new Row("coffee",1,0,0),new Row("milk",1,1,0),new Row("tea",2,2,8)), complete);
            assertEquals(complete.subList(1,3), 示例03_左连接与空行.report(db,true));
        }
    }
}
