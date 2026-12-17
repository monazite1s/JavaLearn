package learn.c02.s04;

// 02.04　配送方式相同的方法签名可以保证重量非负吗？
// 在项目根目录运行 sh 脚本/运行.sh 02 04。对应断言在 配送接口测试.java。

// Java 接口和 TS 的结构类型差在哪里？
// TS 中一个对象具备所需的成员，往往就能传给对应参数。Java 需要有明确的类型关系。
// 即便一个类恰好有 fee 和 name 两个同签名方法，也要通过 implements 或继承建立
// Shipping 身份，才能传给 quote。
//
// 接口变量保存实现对象的引用。传 ByWeight 时，2 公斤调用 fee 得到 6，传
// Pickup 时同样的入口得到 0。调用者只依赖约定，所以新增配送方式可以保留原调用方式。
// 接口的普通抽象方法隐含 public，实现时不能收窄访问权限。

// 接口定义一组可调用的行为。Shipping 规定实现者提供 fee 与 name，
// 还需要约定方法签名表达不了的含义，重量以整千克计，费用以整数元计，空包裹不收费。
// 编译器能检查方法名字、参数和返回类型，是否遵守计价规则要由测试验证。
public class 配送接口 {
    public static void main(String[] args) {
        // 想单独看某一步，可以直接运行对应示例的 main。
        示例01_接口参数.main(args);
        示例02_默认方法.main(args);
        示例03_加急附加费.main(args);
    }

    // 具体类用 implements 声明自己实现约定。
    // 接口中的普通抽象方法隐含 public，具体实现也要公开。
    // 接口可以通过 default 提供带方法体的实例方法。
    // 对每一种实现，description 都按相同顺序组织文字，把变化的名称和价格留给各自的方法。
    interface Shipping {
        int fee(int kg); // 约定接收非负整数千克，返回整数元
        String name();

        // default 方法让多种实现复用描述逻辑。
        // description 里面的 this 仍指向具体配送对象。
        // 它再调用 name() 和 quote(this, kg) 就会用到各自规则。
        // 重量校验放在 quote 入口，所以直接调用实现的 fee 不能假设也经过了那道校验。
        default String description(int kg) {
            return name() + " " + kg + "kg 共" + quote(this, kg) + "元";
        }
    }

    static class ByWeight implements Shipping {
        @Override
        public int fee(int kg) { return 3 * kg; }
        @Override
        public String name() { return "快递"; }
    }

    static class Pickup implements Shipping {
        @Override
        public int fee(int kg) { return 0; }
        @Override
        public String name() { return "自提"; }
    }

    static class Express implements Shipping {
        private final int extra;

        Express(int extra) {
            if (extra < 0) throw new IllegalArgumentException("附加费不能为负");
            this.extra = extra;
        }

        @Override
        public int fee(int kg) {
            if (kg == 0) return 0;
            return 3 * kg + extra;
        }

        @Override
        public String name() { return "加急"; }
    }

    // 直接调用 service.fee(-1) 会绕过 quote 的校验。使用接口前要弄清哪一层保证前置条件。
    // 若这个接口将单独暴露给其他模块，应该把校验也放进各个可公开调用的实现，或者用单独的重量类型在构造时校验。
    static int quote(Shipping shipping, int kg) {
        // 所有对外报价共用的检查集中在一个入口。
        if (kg < 0) throw new IllegalArgumentException("重量不能为负");
        return shipping.fee(kg);
    }

    // 自测　新增 Local 类，非空包裹一律收取 6 元。
    // 用 0、2、10 千克验证费用为 0、6、6，并直接复用 description。
}
