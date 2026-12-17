package learn.c02.s01;

// 02.01　把余额设为 private 后，如何确保扣款失败不会改变余额？
// 在项目根目录运行 sh 脚本/运行.sh 02 01。对应断言在 钱包扣款测试.java。

// 怎样让对象从创建到使用都保持合法？
// 不变量指在一次公开操作开始与结束时都必须为真的条件。
// 这里是 0 ≤ balance ≤ capacity。
// 先在构造器检查初值，再审查所有可能改变余额的入口。
// 若再留一个无条件的 setBalance，调用者就能绕过 spend 和 deposit。

// 钱包需要始终满足 0 ≤ 余额 ≤ 容量。这样的长期约束叫作不变量。
// 每个改变余额的方法都要维护它，构造方法也要建立合法的起点。把字段设为 private，
// 再让外部调用 spend、deposit、balance，使用者只需表达想做的事。
// 方法可以统一处理失败，避免每个调用点都重复检查。
public class 钱包扣款 {
    // 接着运行同包的示例04 从钱包状态转到接口返回值，看看 record 能否阻止调用者修改列表。
    // 项目根目录执行 sh 脚本/运行.sh 02 01 04。
    public static void main(String[] args) {
        // 想单独看某一步，可以直接运行对应示例的 main。
        示例01_公开字段的风险.main(args);
        示例02_扣款前检查余额.main(args);
        示例03_充值与容量上限.main(args);
    }

    // 容量在创建后固定，用 final 表达。余额需要变化，不加 final。
    // 初始参数不合法时无法交付一个有效钱包，所以构造方法抛出异常。
    // 日常余额不足是可预料的操作结果，这里约定返回 false，原余额不变。异常的处理方法在 03 章继续学习。
    static class OpenWallet {
        int balance = 10;
    }

    // 同一个顶层类中的嵌套类可访问彼此的私有成员，所以在本例的 钱包扣款 内直接写余额可能仍能编译。
    // 要观察外部调用者的权限限制，请在同包另一个顶层类尝试读取 wallet.balance，
    // 再改用 wallet.balance()。不要把 private 当成自动检查数值的开关。
    static class Wallet {
        private int balance;
        private final int capacity;

        Wallet() {
            this(10, 100);
        }

        Wallet(int initial, int capacity) {
            // 一开始就保证 0 <= balance <= capacity。
            if (initial < 0 || initial > capacity) {
                throw new IllegalArgumentException("初始余额越界");
            }
            this.balance = initial;
            this.capacity = capacity;
        }

        // 扣 4 前先验证金额，再从 10 改成 6。下次扣 7 返回 false 且余额仍为 6。
        // 若先扣再判断，调用者虽收到失败，下一次读取却会看到负数。失败后状态未变本身就是契约。
        boolean spend(int amount) {
            if (amount <= 0 || amount > balance) return false;
            balance -= amount;
            return true;
        }

        // 充值用 amount > capacity - balance 判断。
        // 已知容量合法且余额受约束，相减仍在范围内。若先计算 balance + amount，一个很大的
        // int 正数可能使结果溢出变负，反而绕过上限。
        // 字段可见性控制访问，校验逻辑负责合法性，两者还不能解决多线程同时扣款。
        boolean deposit(int amount) {
            // 先计算余量，避免直接相加造成 int 溢出。
            if (amount <= 0 || amount > capacity - balance) return false;
            balance += amount;
            return true;
        }

        int balance() {
            return balance; // 交给调用者的是一个整数值
        }
    }

    // 自测　以 5 元余额创建钱包，依次尝试支出 -1、充值 0，每一步均应返回 false 且余额仍为 5。
}
