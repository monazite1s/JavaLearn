package learn.c01.s01;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

// 10000 分时会员应付 10000，非会员应付 10600。
// 把同一笔订单只换一个身份，能区分门槛错误和布尔条件错误。
class 运费计算测试 {
    @Test
    void addsOneBoxOnlyWhenNecessary() {
        assertEquals(0, 运费计算.boxes(0, 6));
        assertEquals(2, 运费计算.boxes(12, 6));
        assertEquals(3, 运费计算.boxes(14, 6));
    }

    @Test
    void zeroCapacityHasNoQuotient() {
        assertThrows(ArithmeticException.class, () -> 运费计算.boxes(14, 0));
    }

    @Test
    void bothConditionsAreRequiredForFreeShipping() {
        assertEquals(10599L, 运费计算.total(9999, true));
        assertEquals(10000L, 运费计算.total(10000, true));
        assertEquals(10600L, 运费计算.total(10000, false));
    }

    @Test
    void 会员按内容识别并决定实际运费() {
        String vip = new String("VIP");
        assertTrue(运费计算.isMember(vip));
        assertFalse(运费计算.isMember(null));
        assertFalse(运费计算.isMember("vip"));
        assertEquals(10_000L, 运费计算.total(10_000, 运费计算.isMember(vip)));
        assertEquals(10_600L, 运费计算.total(10_000, 运费计算.isMember(null)));
    }
}
