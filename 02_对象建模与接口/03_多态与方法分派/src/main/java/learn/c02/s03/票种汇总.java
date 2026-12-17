package learn.c02.s03;

// 02.03　把学生票赋给普通票类型的变量，哪些调用在编译时就决定了？
// 在项目根目录运行 sh 脚本/运行.sh 02 03。对应断言在 票种汇总测试.java。

// 同一张免票为什么一会儿叫一般票，一会儿又免费？
// 把 FreeTicket free 赋给 Ticket asTicket
// 只改变可以使用哪些成员的静态视角。对象没有被复制，里面也没有凭空多出一张普通票。
// 编译器看不到 asTicket.reason()，因为 Ticket 没承诺这个方法。

// 先区分两个时刻。编译时，变量的声明类型决定允许通过它调用哪些成员，也影响从多个重载方法里选择哪个签名。
// 运行时，对可重写的实例方法，JVM 根据对象实际类型寻找执行的版本。
// 这里把前者称为静态类型，把变量所指对象的类型称为动态类型。
public class 票种汇总 {
    // 把 FreeTicket 赋给 Ticket 变量是一种向上转型。
    // 这个操作没有产生第二个对象，原来写在子类里的行为仍然存在。
    // 先盯住同一个对象，只改变访问它的变量类型，就能把两种选择规则分开观察。
    public static void main(String[] args) {
        // 想单独看某一步，可以直接运行对应示例的 main。
        示例01_向上转型.main(args);
        示例02_重载与重写.main(args);
        示例03_混合票种汇总.main(args);
    }

    static class Ticket {
        int price() { return 20; }
    }

    static class FreeTicket extends Ticket {
        @Override
        int price() { return 0; }

        String reason() { return "活动赠送"; }
    }

    // 不能通过 asTicket.reason() 直接访问子类新方法，即使运行时它确实指向免票。
    // 无条件强制转换也有风险，普通票会触发 ClassCastException。
    // 若每种票都需要描述来源，可把这个行为提升为父类方法，避免逐一判断类型。
    static class HalfTicket extends Ticket {
        @Override
        int price() { return super.price() / 2; }
    }

    // 第一步在编译期。classify 有两个同名签名，实参表达式 free 的声明类型更具体，选
    // FreeTicket 版本。asTicket 的声明类型只有 Ticket，选 Ticket 版本。
    // 即使运行时知道它是免票，也不会重新做一次重载选择。
    // 方法同名，参数类型不同，形成重载。
    static String classify(Ticket ticket) { return "一般票参数"; }
    static String classify(FreeTicket ticket) { return "免票参数"; }

    // 第二步在运行期。asTicket.price() 的签名已确定，虚方法实现由接收者的实际类型决定。
    // FreeTicket 覆盖了 price，于是结果为 0。
    // total 只要依赖这个公共入口，就能汇总未来加入的票种。字段访问和静态方法不套用这条重写规则。
    static int total(Ticket[] tickets) {
        int sum = 0;
        for (Ticket ticket : tickets) {
            sum += ticket.price(); // 每次循环都可能进入不同的实现
        }
        return sum;
    }

    // 自测　把半价票放到开头，再添加一张免票。预测各步小计，验证总价仍是 50，并说明顺序为何只影响过程。
}
