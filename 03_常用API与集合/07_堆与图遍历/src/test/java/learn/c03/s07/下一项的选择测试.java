package learn.c03.s07;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class 下一项的选择测试 {
    @Test void 和全量排序做交叉核对且保留重复请求() {
        var random = new Random(17);
        for (int n = 0; n < 40; n++) {
            var values = random.ints(n, 1, 12).boxed().toList();
            for (int k : List.of(0,1,2,8,50)) {
                var sorted = values.stream().sorted(Comparator.reverseOrder()).limit(k).toList();
                assertEquals(sorted, 示例01_最慢的请求.slowest(values,k));
            }
        }
    }

    @Test void 负数没有业务含义() {
        assertThrows(IllegalArgumentException.class, () -> 示例01_最慢的请求.slowest(List.of(),-1));
    }

    @Test void 有环共享依赖和不可达节点() {
        var graph = Map.of("A",List.of("B","C"), "B",List.of("D"), "C",List.of("D"),
                "D",List.of("A"),"E",List.of("A"));
        var result = 示例02_模块依赖的最短距离.distances(graph,"A");
        assertEquals(Map.of("A",0,"B",1,"C",1,"D",2),result);
        assertFalse(result.containsKey("E"));
    }

    @Test void 优先处理短路径且允许叶子省略空列表() {
        var graph = Map.of("A",List.of("B","C"),"B",List.of("D"),"D",List.of("X"),"C",List.of("X"));
        assertEquals(2, 示例02_模块依赖的最短距离.distances(graph,"A").get("X"));
        assertEquals(Map.of("X",0), 示例02_模块依赖的最短距离.distances(graph,"X"));
    }
}
