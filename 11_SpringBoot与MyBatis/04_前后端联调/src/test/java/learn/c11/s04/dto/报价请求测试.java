package learn.c11.s04.dto;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

// 01. assertNotSame 核对两次 new 产生了不同实例，assertEquals 调用 equals 比较规范化后的值。
//     如果删除 strip()，第一条断言仍通过，第二条就会暴露空白没有被处理。
class 报价请求测试 {
    @Test
    void 去掉两端空白后可以按值比较() {
        var input = new 报价请求("  TEA ", 2);
        var expected = new 报价请求("TEA", 2);
        assertNotSame(expected, input);
        assertEquals(expected, input);
        assertNotEquals(new 报价请求("tea", 2), input);
    }

    @Test
    void 编码必须包含有效字符() {
        assertThrows(IllegalArgumentException.class, () -> new 报价请求(null, 1));
        assertThrows(IllegalArgumentException.class, () -> new 报价请求("  ", 1));
    }

    // 02. 缺失数量和数量为零都抛 IllegalArgumentException，单独检查异常类型无法识别判断顺序写反的情况。
    //     这里核对的是本地构造器的提示，下一节 HTTP 客户端只依赖稳定错误码。
    @Test
    void 缺失和零是两种错误() {
        var missing = assertThrows(IllegalArgumentException.class, () -> new 报价请求("TEA", null));
        var zero = assertThrows(IllegalArgumentException.class, () -> new 报价请求("TEA", 0));
        assertEquals("缺少数量", missing.getMessage());
        assertEquals("数量必须在 1 到 99 之间", zero.getMessage());
    }

    @Test
    void 上限按下单件数判断() {
        assertEquals(99, new 报价请求("TEA", 99).quantity());
        assertThrows(IllegalArgumentException.class, () -> new 报价请求("TEA", 100));
    }
}
