package learn.c11.s04;

import java.util.Map;
import java.util.Optional;
import org.springframework.stereotype.Service;

// 01. 在 quote 打断点，观察 TEA、2 怎样变成 3980 分。@Service 让 Spring 管理这个类，默认单例会被多个请求复用。
//     把本次购买数量放在方法局部变量里。如果改存到共享字段，另一个用户的请求可能在计算前把它改掉。
@Service
public class 报价服务 {
    // 02. Map.of 创建不可修改的价格表，final 只限制字段不能换指向。信任的价格来自服务端，客户端只决定买什么、买几件。
    //     这里没有数据库写入、锁价或库存预留。下单前仍应重新核对成交条件。
    private final Map<String, Long> prices = Map.of("TEA", 1990L, "MILK", 650L);

    // 03. 请求和响应各有自己的数据传输对象（DTO）。输出多出单价和总价，字段名带 Cents 以免前端再乘一次 100。
    //     本例金额都在 JS 安全整数范围内。换成长整型订单号时要另约定字符串传输，避免前端悄悄丢失精度。
    public record 报价结果(String sku, int quantity, long unitPriceCents, long totalCents) {}

    public Optional<报价结果> quote(报价请求 request) {
        // 04. JS 的 Map.get 未命中返回 undefined，这里的 Java Map.get 返回 null。
        //     若把左边写成 long，自动拆箱会在下一行判空之前抛空指针异常。此时未知商品会意外变成服务器错误。
        Long unitPrice = prices.get(request.sku());
        if (unitPrice == null) {
            return Optional.empty();
        }
        int quantity = request.quantity();
        // 05. Optional.empty() 表示查不到商品，由接口映射到 404。走到这里已查到单价，可安全地拆箱做乘法。
        //     把请求改成 MILK、3，在返回处观察 unitPrice 为 650，预期 totalCents 为 1950。
        return Optional.of(new 报价结果(request.sku(), quantity, unitPrice, unitPrice * quantity));
    }
}
