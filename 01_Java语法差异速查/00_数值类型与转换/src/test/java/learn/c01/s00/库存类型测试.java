package learn.c01.s00;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

// 12 × 1990 看不出计算宽度。让两个操作数各自不越界、乘积超过 int 上限，才会暴露强转放错位置。
class 库存类型测试 {
    @Test
    void calculatesInCents() {
        assertEquals(23880L, 库存类型.inventoryValue(12, 1990));
        assertEquals(0L, 库存类型.inventoryValue(0, 1990));
    }

    @Test
    void promotesBeforeMultiplying() {
        assertEquals(3_000_000_000L, 库存类型.inventoryValue(100_000, 30_000));
    }

    @Test
    void checksBothEndsOfTheAllowedRange() {
        assertFalse(库存类型.canShip(12, 0));
        assertTrue(库存类型.canShip(12, 1));
        assertTrue(库存类型.canShip(12, 12));
        assertFalse(库存类型.canShip(12, 13));
    }
}
