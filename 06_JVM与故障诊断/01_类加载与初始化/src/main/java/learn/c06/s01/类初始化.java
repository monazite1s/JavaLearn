package learn.c06.s01;


// 06.01　找到 Class、执行静态初始化和构造两个实例分别发生几次？
// 在项目根目录运行 sh 脚本/运行.sh 06 01。对应断言在 类初始化测试.java。

// 取得 Class 对象后，静态代码是否已经执行？
// 加载根据二进制名取得类定义，链接包含验证、准备和解析，初始化才执行类的初始化逻辑。解析允许按需发生。
// 区分这些阶段，才能解释为什么能查到类信息，却没看到 static 块里的计数变化。
//
// 类的身份还与定义它的加载器有关。来自不同定义加载器的同名类可能互不兼容。
// 嵌套类尤其要分清源码中的点号与二进制名里的美元符号。
// 排查反射查找时先打印 getName 和 getClassLoader。

// 加载负责取得类的二进制表示并建立运行时类型。链接包含验证、准备和解析，部分解析可以延迟。
// 初始化阶段才执行相应的静态字段初始化表达式和静态块。对同一个运行时类，成功初始化只发生一次。
// 每次 new 则会为新实例执行相应的构造逻辑。
/** 拿到一个类的 Class 对象时，静态初始化块已经执行了吗？ */
public class 类初始化 {
    static int calls;
    static int instances;

    static class Target {
        // 计数器放在外部类，观察时就不必读取 Target 的静态字段。
        static { calls++; }
        Target() { instances++; }
    }

    // 拿到类型。新进程中通过类字面量取得二进制名称，末尾可以看到 类初始化$Target。
    // 随后用 false 查找，输出初始化次数 0。
    // 类字面量本身已经能返回 Class，这一步无法证明首次加载恰好发生在哪一行。
    // 1. 指明类加载器，显式选择是否请求初始化。
    static Class<?> load(String name, boolean initialize) throws Exception {
        // Class.forName 的三个参数分别给出二进制名、是否要求初始化、用哪个加载器查找。
        // 先传 false 可以取得 Class 而不主动触发初始化。
        // 再传 true 时，首次成功初始化让 calls 增加一次。同一个类重复请求初始化不会再跑这段逻辑。
        // 每次 new 才会走实例构造器，增加 instances。
        return Class.forName(name, initialize, 类初始化.class.getClassLoader());
    }

    // 主动初始化。将参数改成 true，第一次返回后计数为 1。第二次仍然为 1，两次的 Class 引用相同。
    // 比较时保持类加载器一致很重要。
    // 2. 请求两次初始化，观察是否获得相同的 Class。
    static boolean repeat(String name) throws Exception {
        Class<?> first = load(name, true);
        System.out.println("  首次初始化后=" + calls);
        return first == load(name, true);
    }

    // 构造实例。连续创建两个对象，得到实例数 2。它们的引用不同，类型相同，初始化次数保持 1。
    // 重新启动本例会得到新的进程，计数从头开始。
    // 3. 创建不同实例，比较它们对应的类型。
    static boolean sameType(Object a, Object b) {
        return a.getClass() == b.getClass();
    }

    public static void main(String[] args) throws Exception {
        String name = Target.class.getName();
        var type = load(name, false);
        System.out.println("实验1 找到=" + type.getName() + " 初始化=" + calls);
        System.out.println("实验2 类型相同=" + repeat(name) + " 初始化=" + calls);
        var a = new Target();
        var b = new Target();
        System.out.println("实验3 实例数=" + instances + " 对象相同=" + (a == b)
            + " 类型相同=" + sameType(a, b) + " 初始化=" + calls);
    }

    // 如果把计数器放进 Target 再直接读取其可变静态字段，观察动作本身就可能触发初始化。
    // 这里只通过外部字段记录可见动作。静态块执行次数也无法证明字节码验证、符号解析等内部动作在何时完成。
    // 自测　用 new Target().getClass() 代替类字面量。可先构造实例前类必须完成初始化。
    // 验收时第一次计数为 1，最后实例数为 3。
}
