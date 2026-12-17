package learn.c11.s04.dto;

// 01. 在 IDEA 运行本类的 main。看一看两次 new，为什么同一组数据会打印出 false 和 true？
//     TS interface 编译后会擦除。record 是运行时存在的类，自动生成访问器、equals、hashCode 等。
//     字段引用固定也只保证浅层不可变。若以后放入一个可变 List，列表里的元素仍可能变化。
public record 报价请求(String sku, Integer quantity) {
    // 02. 这是紧凑构造器，参数来自上一行的组件声明。此处的 sku 是参数，strip() 会返回去掉两端空白的文本。
    //     只有构造器正常结束，编译器才把最终参数写入字段。把断点放到 strip()，单步观察 " TEA " 变成 "TEA"。
    public 报价请求 {
        if (sku == null || sku.isBlank()) {
            throw new IllegalArgumentException("缺少商品编码");
        }
        sku = sku.strip();
        // 03. Integer 是能接收 null 的包装类型。int 只能装整数，无法保留“没传”的信息。
        //     如果先判断 quantity < 1，Java 会尝试把 null 拆成 int，抛 NullPointerException，写好的缺失提示就用不上了。
        if (quantity == null) {
            throw new IllegalArgumentException("缺少数量");
        }
        if (quantity < 1 || quantity > 99) {
            throw new IllegalArgumentException("数量必须在 1 到 99 之间");
        }
    }

    public static void main(String[] args) {
        // 04. var 让编译器推断局部变量类型。把 fromForm 再赋为字符串会编译失败。
        //     访问组件用 fromForm.sku()。注意这对括号，调用的是编译器生成的方法。
        var fromForm = new 报价请求(" TEA ", 2);
        var fromCache = new 报价请求("TEA", 2);
        System.out.printf("sku=%s, quantity=%d%n", fromForm.sku(), fromForm.quantity());
        // 05. 两次 new 得到不同实例，== 比较引用得到 false。这里 record 的 equals 会逐项比较同类型记录的字段。
        //     把第二个编码改成 "tea"，两个结果就都为 false。strip 只去空白，不改变大小写。
        System.out.println("同一对象=" + (fromForm == fromCache));
        System.out.println("字段相等=" + fromForm.equals(fromCache));
    }
}
