package learn.c12.s01;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

// 对照 库存协作.java 的行为。将返回值和交互记录分开断言。非法数量应短路，合法请求只能查询给定商品。
class 库存协作测试 {
    @Test
    void skipsInvalidRequests() {
        var stock = mock(库存协作.Stock.class);
        assertFalse(库存协作.canBuy(stock, "A", 0));
        assertFalse(库存协作.canBuy(stock, "A", -1));
        // 即使返回值正确，多发一次查询也是错误。
        // 即使把 && 两边交换，前两条断言依旧可能通过。缺了这一行，就无法阻止无效请求占用下游连接。
        verifyNoInteractions(stock);
    }

    @Test
    void acceptsExactStock() {
        // 准备替身和指定返回值。
        var stock = mock(库存协作.Stock.class);
        when(stock.available("A")).thenReturn(2);

        // 执行业务一次，分别检查结果与调用行为。
        boolean allowed = 库存协作.canBuy(stock, "A", 2);
        assertTrue(allowed);
        verify(stock).available("A");
        verifyNoMoreInteractions(stock);
    }

    @Test
    void checksOnlyTheRequestedProduct() {
        var stock = mock(库存协作.Stock.class);
        when(stock.available("B")).thenReturn(1);
        assertFalse(库存协作.canBuy(stock, "B", 2));
        verify(stock).available("B");
        verifyNoMoreInteractions(stock);
    }

    @Test
    void propagatesLookupFailure() {
        var stock = mock(库存协作.Stock.class);
        var failure = new IllegalStateException("库存服务暂不可用");
        when(stock.available("A")).thenThrow(failure);
        // 服务出错和库存不足是两种结果，调用方需要能区分。
        assertSame(failure, assertThrows(IllegalStateException.class,
            () -> 库存协作.canBuy(stock, "A", 1)));
        verify(stock).available("A");
    }
}
