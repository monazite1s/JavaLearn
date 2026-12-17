package learn.c03.s02;

import java.util.List;
import java.util.ArrayList;

// 03.02　从整数列表复制到数值列表，读的一端和写的一端分别该允许哪些类型？
// 在项目根目录运行 sh 脚本/运行.sh 03 02。对应断言在 泛型复制测试.java。

// 尖括号里何时写 T，何时写问号？
// 先把方法里的类型参数当成需要一起解的约束。static <T> T firstOr(T[]
// values, T fallback) 里，第一个 <T> 声明变量，第二个 T 是结果类型，
// 后面两处规定参数怎样和它关联。编译器可以根据实参和期望的结果推断 T。
// 调用另一次 firstOr 可以重新选类型。
//
// Java 泛型大多通过擦除实现。编译器检查这些约束并在需要时插入转换，运行中不能靠
// instanceof List<String> 去鉴定未知对象中每个元素的类型。
// 外部 JSON 进来仍要反序列化和校验。

// 泛型让类型成为声明的一部分。Box<T> 中的 T 是类型参数，
// 写 Box<String> 时给它传入类型实参 String，于是构造参数、
// get 的返回值和 replace 的参数就能保持一致。
// 编译器可以在运行前发现试图把整数放入字符串盒子的错误。
public class 泛型复制 {
    public static void main(String[] args) {
        // 想单独看某一步，可以直接运行对应示例的 main。
        示例01_泛型类.main(args);
        示例02_泛型方法.main(args);
        示例03_上下界通配符.main(args);
    }

    // 类声明中的 T 可以在实例方法里使用。
    // 独立的静态方法需要声明自己的类型参数，所以 firstOr 的返回类型前面还有一对尖括号。
    // 不同声明里都叫 T，不代表它们共享同一个类型。
    static class Box<T> {
        private T value;

        Box(T value) { this.value = value; }

        T get() { return value; }

        T replace(T next) {
            T previous = value;
            value = next;
            return previous;
        }
    }

    static <T> T firstOr(T[] values, T fallback) {
        if (values.length == 0) return fallback;
        return values[0];
    }

    // 问号表示已经有一个具体类型，但这段代码并不知道它是哪一个。
    // List<? extends Number> 可能装 Integer，也可能装 Double。
    // 取出来都能当 Number 使用，塞进一个 1.5 却可能污染整数列表。
    // 因此即使列表本身可修改，编译器也不准这样添加。
    static double sum(List<? extends Number> numbers) {
        double result = 0;
        for (Number n : numbers) result += n.doubleValue();
        return result;
    }

    // 把 appendAll 的 T 显式定为 Integer 看另一端。
    // List<? super Integer> 可以是 List<Number> 或
    // List<Object>，放入整数对它们都安全。取出旧元素却可能是 1.5，甚至是字符串。
    // 能安全承诺的读取类型只有 Object。能调用 add 还需要实际对象支持修改，List.of
    // 创建的列表会在运行时拒绝它。
    // List<Integer> 不能直接赋给 List<Number>。
    // 想象赋值成立，就能通过后者放入小数，破坏原列表只能装整数的承诺。
    // 反过来，目标列表只保证能接收 T，从中读取的现有元素可能是其他类型，不能直接当成 T。
    static <T> void appendAll(List<? extends T> source, List<? super T> target) {
        // 本例约定来源与目标是不同的列表。
        for (T value : source) target.add(value);
    }

    // 自测　给 Box 增加 boolean isEmpty()，约定值为 null 时为空。
    // 初始放入 null，替换为“茶”后应依次得到 true 和 false。
}
