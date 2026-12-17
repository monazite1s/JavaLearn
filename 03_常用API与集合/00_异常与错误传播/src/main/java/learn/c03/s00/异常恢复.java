package learn.c03.s00;

// 03.00　同样是无法使用的输入，什么时候给默认值，什么时候向上抛出带行号的异常？
// 在项目根目录运行 sh 脚本/运行.sh 03 00。对应断言在 异常恢复测试.java。

// 把错误交给谁，哪一行还能继续执行？
// 一个方法正常返回时，调用处拿到值，继续完成当前表达式。
// throw 让本次调用沿调用栈向外寻找匹配的 catch。
// 中间的方法会退出，已经做过的写入不会自动撤销。先看谁有足够的信息作决定，再选择捕获位置。
//
// 把 try 移到整个循环外面，第一次异常就会跳出循环，末尾的 5 再也不会累加。
// 选择逐行导入还是整批拒绝决定了捕获范围。若整批写库必须一起撤回，还需要事务。

public class 异常恢复 {
    public static void main(String[] args) {
        // 想单独看某一步，可以直接运行对应示例的 main。
        示例01_转换失败与回退.main(args);
        示例02_捕获并保留根因.main(args);
        // 看第 2 行的 x。parseInt 无法得到整数，parseQuantity
        // 给原异常加上行号并传给上层。外层的 sum += 没有完成，累计仍是 3。
        // 第 3 行的 -2 能解析，通过格式检查后才被业务规则拒绝。两个错误需要不同的提示。
        示例03_逐行恢复.main(args);
    }

    // Integer.parseInt 失败时抛出 NumberFormatException，属于运行时异常。
    // 自定义的 ImportFailure 直接继承 Exception，属于受检异常。
    // 用 throws 在方法签名里声明它可能离开方法，调用方必须捕获或继续声明。
    // 真正创建并抛出异常的语句使用 throw。
    static int parse(String text, int fallback) {
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    // Java 在编译时把异常分成两组。RuntimeException 及其子类和 Error
    // 这一支不要求声明，其余受检异常需要捕获或声明 throws。
    // NumberFormatException 属于前者。
    // 这里自己定义的 ImportFailure 直接继承 Exception，调用
    // parseQuantity 时，编译器会要求你交代失败路径。
    // throws 只是写进方法契约，真正抛出用 throw。
    // 用 catch (Exception e) 返回 0 容易把其他编程错误误当成格式错误。
    // 本例约定每行都是非 null 文本，只捕获预期的数字转换异常。
    // 也不要在 finally 里 return，否则可能覆盖正常返回值甚至吞掉异常。
    // 受检异常要求调用者显式处理或继续声明 throws。
    static class ImportFailure extends Exception {
        ImportFailure(String message, Throwable cause) {
            super(message, cause);
        }
    }

    static int parseQuantity(String text, int line) throws ImportFailure {
        int value;
        try {
            value = Integer.parseInt(text.strip());
        } catch (NumberFormatException cause) {
            throw new ImportFailure("第" + line + "行无法转为整数", cause);
        }
        // 负数可以成功解析，但违反数量约束，没有底层转换异常。
        if (value < 0) throw new ImportFailure("第" + line + "行数量为负", null);
        return value;
    }

    // 自测　针对只含空格的第 4 行，单独提示“第4行为空”。
    // 提示在 strip 后先调用 isEmpty，断言该错误没有底层原因。
}
