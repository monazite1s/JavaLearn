package learn.c11.s04;


// 01. 这是本节独立的请求 DTO，保留简化练习中的构造约束。Jackson 把 JSON 字段绑定到构造参数。
//     例如 {"sku":"TEA","quantity":2} 只传商品和件数，客户端没有定价权。
public record 报价请求(String sku, Integer quantity) {
    public 报价请求 {
        // 02. 空白编码会触发 400，" TEA " 去空白后可以命中。小写 "tea" 也能构造成功，但在价格表里查不到，会得到 404。
        if (sku == null || sku.isBlank()) {
            throw new IllegalArgumentException("缺少商品编码");
        }
        sku = sku.strip();
        // 03. 短路求值让 null 在拆箱前被处理。传数字 0 可进入构造器但会在范围检查失败。
        //     字符串 "2" 则按本节配置在转换阶段失败。两种输入都返回 400，在这里打断点才能区分。
        if (quantity == null) {
            throw new IllegalArgumentException("缺少数量");
        }
        if (quantity < 1 || quantity > 99) {
            throw new IllegalArgumentException("数量必须在 1 到 99 之间");
        }
    }
}
