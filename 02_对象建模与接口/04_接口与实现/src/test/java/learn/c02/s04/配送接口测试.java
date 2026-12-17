package learn.c02.s04;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

// 对照 配送接口.java 的行为。拿负重量调用统一入口，区分类型声明和运行时参数检查。
class 配送接口测试 {
    @Test
    void example() {
        assertEquals(12, 配送接口.quote(new 配送接口.ByWeight(), 4));
    }

    @Test
    void boundary() {
        assertEquals(0, 配送接口.quote(new 配送接口.ByWeight(), 0));
    }

    @Test
    void servicesShareValidationAndDescribeTheirOwnPrices() {
        配送接口.Shipping express = new 配送接口.Express(5);
        assertEquals("加急 2kg 共11元", express.description(2));
        assertEquals(0, 配送接口.quote(express, 0));
        assertEquals(0, 配送接口.quote(new 配送接口.Pickup(), 8));
        assertThrows(IllegalArgumentException.class, () -> 配送接口.quote(express, -1));
    }
}
