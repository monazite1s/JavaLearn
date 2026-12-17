package learn.c03.s06;

import java.util.Comparator;
import java.util.HashMap;
import java.util.TreeMap;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import learn.c03.s06.示例01_碰撞与覆盖.Key;

class 键的身份测试 {
    @Test void 碰撞保留两个不同的键() {
        var map = new HashMap<Key,String>();
        Key a = new Key(1), b = new Key(2);
        assertEquals(a.hashCode(), b.hashCode());
        assertNotEquals(a,b);
        map.put(a,"A");
        map.put(b,"B");
        assertEquals("A", map.put(new Key(1),"C"));
        assertEquals(2,map.size());
        assertEquals("B",map.get(b));
        assertEquals("C",map.get(a));
    }

    @Test void 精确匹配与相邻键各有边界() {
        var tree = 示例02_范围与比较规则.versions();
        assertNull(tree.get(19));
        assertNull(tree.floorKey(7));
        assertEquals(17, tree.floorKey(19));
        assertEquals(17, tree.floorKey(17));
        assertEquals(11, tree.lowerKey(17));
    }

    @Test void 视图受边界约束且共享修改() {
        var tree = 示例02_范围与比较规则.versions();
        var range = tree.subMap(11,true,21,false);
        assertEquals(List.of(11,17), List.copyOf(range.keySet()));
        range.remove(11);
        assertFalse(tree.containsKey(11));
        assertThrows(IllegalArgumentException.class, () -> range.put(21,"outside"));
    }

    @Test void 比较相等的名字共用一个映射() {
        var tree = new TreeMap<String,Integer>(Comparator.comparingInt(String::length));
        tree.put("app",1);
        assertEquals(1,tree.put("web",2));
        assertEquals(2,tree.get("app"));
        assertEquals(1,tree.size());
    }
}
