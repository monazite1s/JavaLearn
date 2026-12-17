package learn.c02.s00;

// 02.00　三个变量指向两台取号机，号码究竟由谁保存？
// 在项目根目录运行 sh 脚本/运行.sh 02 00。对应断言在 取号窗口测试.java。

// new、构造器与 this 如何连在一起？
// 类规定每个对象有哪些字段、能做哪些操作。执行 new Counter("东窗", 4) 时，
// 新的对象有自己的一组字段，构造器把调用者给出的初始值写进去。局部变量 east 拿到引用。
// 另一次 new 即使参数一模一样，也会有另一份状态。
//
// Counter 写成 static 嵌套类只是说明构造它无须先创建外层窗口示例。
// count 依旧属于实例。若把 count 自身改为 static，各窗口就会共享一个类字段。
// 给 east 取号可能改变 west 看到的数字。

// 类定义一类对象具有什么数据、能执行哪些动作。这里把窗口名和已发号码称为字段，把取号、查看状态写成实例方法。
// 对象把这些字段和方法联系起来。调用 east.next() 时，方法里的 this 指东窗那台机器。
// 换成 west.next()，执行同一段逻辑，读写的却是西窗自己的计数。
public class 取号窗口 {
    // 把 this.count = count 写成 count = count 会把参数赋值给它自己，
    // 实例字段仍是默认值 0。若把计数器字段改为 static，所有窗口将共享同一份值，创建西窗也会改动东窗。
    // 注意区分嵌套类声明上的 static 和字段上的 static。
    public static void main(String[] args) {
        // 想单独看某一步，可以直接运行对应示例的 main。
        示例01_创建独立对象.main(args);
        示例02_引用与别名.main(args);
        示例03_复制对象状态.main(args);
    }

    // 构造方法与类同名，没有返回类型。
    // new Counter("东窗", 4) 建立对象并设置初始状态，变量 east 保存指向它的引用。
    // 构造参数只在这次调用中可见，字段会在调用结束后继续保存值。
    // static 修饰嵌套类，表示创建 Counter 时不必先创建 取号窗口。
    // name 和 count 都没有 static，每个 Counter 各自保存一份。
    static class Counter {
        final String name;
        int count;

        Counter(int count) {
            this("普通窗口", count); // 复用另一个构造方法，必须写在首行
        }

        Counter(String name, int count) {
            this.name = name;
            // 在 this.count = count 中，右边是本次调用的形参，左边是当前对象的字段。
            // 误写成 count = count 只是给形参自己赋值，字段会留在初始的 0。
            // 把 east.next() 换成 west.next() 时，执行的代码相同，this
            // 指向的对象却变了。
            this.count = count; // 左边是字段，右边是参数
        }

        int next() {
            return ++count; // 先加一，再返回本次号码
        }

        String describe() {
            return name + "=" + count;
        }
    }

    // 自测　返回下一张票的号码，不修改 count。
    // 以 4 开始，两次 peek 和随后一次 next 都应返回 5。
    // 可先在 peek 中计算 count + 1。
}
