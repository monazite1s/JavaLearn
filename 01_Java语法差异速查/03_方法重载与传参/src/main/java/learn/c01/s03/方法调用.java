package learn.c01.s03;

// 01.03  把 120 显示成 100%，原值还需要保留给日志。默认区间应该放在哪里？
// 在项目根目录运行 sh 脚本/运行.sh 01 03。

// 方法名相同，编译器怎么决定调用哪一个？
// 先读声明。static 表示调用不依赖某个实例。
// 紧跟的 int 是调用者能拿到的结果类型，括号里则约束本次调用要提供的实参。
// Java 用方法名和参数类型序列区分这些重载，只改返回类型无法再声明一个重载。
//
// 每次调用都得到自己的局部变量。基本类型复制数值，引用类型复制的是指向对象的引用。
// 给形参重新赋值不会替调用者改变量，沿着复制的引用修改同一个数组却会让调用者看到变化。下一节用排序验证。

public class 方法调用 {
    public static void main(String[] args) {
        // 01. 接收返回值，原始输入仍然保留，方便排查超范围的数据。
        int raw = 120;
        // 这里传递的是 int 值的一份副本。函数的返回值需要单独接收，调用完成后 raw 仍是 120。
        int progress = clamp(raw);
        System.out.println("原始 " + raw + "，显示 " + progress);

        // 02. 编译器根据实参的数量与类型选择重载。
        System.out.println("音量 " + clamp(12, 0, 10));
        System.out.println("温度 " + clamp(-25, -10, 40));

        // 03. 方法也能组合。先限制进度，再用结果生成文字。
        System.out.println(label(65));
        System.out.println(label(123));
    }

    // clamp(120) 先匹配一参版本。这个方法体把 0、100 作为实参再调用三参版本。
    // 默认区间写在方法体里，Java 没有自动补这两个参数。
    // 若改成直接 return value，仍能编译，但测试会看到 120 超出了约定范围。
    // TS 重载签名常共用一份 JS 实现。这里两个 Java 方法都能执行，编译器在调用处按参数选择版本。
    // Java 没有 JS 那样的形参默认值语法。单参重载只负责补齐参数，从而避免写两遍区间规则。
    static int clamp(int value) {
        // 默认边界只在这一处定义。三参数版本负责真正的判断。
        return clamp(value, 0, 100);
    }

    static int clamp(int value, int min, int max) {
        // 在此断点检查第一次调用，value=120、min=0、max=100。
        // min 和 max 相等时只有一个合法值，仍然是有效区间。
        if (min > max) throw new IllegalArgumentException("下限不能大于上限");
        if (value < min) return min;
        if (value > max) return max;
        return value;
    }

    static String label(int value) {
        return "当前进度 " + clamp(value) + "%";
    }

    // 自测　把单参版本的上限改为 10。clamp(56) 变成 10，显式指定范围的 clamp(56, 0, 100) 仍是 56。
}
