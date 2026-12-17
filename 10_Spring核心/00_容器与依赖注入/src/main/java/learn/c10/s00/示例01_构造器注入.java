package learn.c10.s00;


// 10.00 / 01　根目录执行 sh 脚本/运行.sh 10 00 01。
// 对照主例 依赖注入.java，这次只看“构造器注入”。
public class 示例01_构造器注入 {
    public static void main(String[] args) throws Exception {
        // 先看构造器签名，再看传进去的实例。能把单价替换成一个很小的函数，
        // 意味着这一层可以在不启动容器的情况下做单元测试。

        // 构造器接收一个 Price。传入的三种实现分别返回 10、8、0。
        // 购买数量始终为 4，得到 40、32、0。改变的是依赖，计算公式保持不变。
        // 固定购物数量，让三种价格策略复用同一段乘法。
        依赖注入.Price regular = () -> 10;
        依赖注入.Price discount = () -> regular.unit() - 2;
        依赖注入.Price gift = () -> 0;
        for (依赖注入.Price price : new 依赖注入.Price[]{regular, discount, gift}) {
            var checkout = new 依赖注入.Checkout(price);
            System.out.printf("单价=%d，购买四件=%d%n", price.unit(), checkout.total(4));
        }
    }
}
