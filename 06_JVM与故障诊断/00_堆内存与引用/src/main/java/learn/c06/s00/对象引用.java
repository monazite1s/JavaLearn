package learn.c06.s00;

import java.util.Arrays;

// 06.00　同一数组传入方法，改元素和重新赋值为什么影响不同？
// 在项目根目录运行 sh 脚本/运行.sh 06 00。对应断言在 对象引用测试.java。

// 方法返回以后，哪一份数据还在？
// 每次方法调用在虚拟机的抽象模型中对应一个栈帧，里面有局部变量和计算时使用的操作数栈。
// 递归调用同一个方法也有各自的帧。帧随方法结束退出。
// 对象和数组则由共享的堆管理，是否仍有路径能访问它们，和某一次方法是否返回是不同的问题。
//
// 这个模型用来推断程序能观察到的行为。JIT 可能消除某些分配，
// 不要靠“局部变量都在栈上”来估计实际内存。真正排查时要找还有谁持有目标对象，并核对运行时采样。

// 按 JVM 规范的抽象模型，每次调用方法都会有对应的栈帧，形参占用局部变量位置。
// 数组属于对象，逻辑上在堆中分配。
// Java 按值传参，传入整数时复制数字，传入数组时复制指向同一对象的引用值。
// 两个箭头能指向同一个数组，但依然可以分别改指向。
/** 方法里改了数组，又换了一个新数组，调用方究竟能看到哪一步？ */
public class 对象引用 {
    // 局部数值。number 初值 7，形参 value 加一后返回 8。
    // 调用方只打印返回值，没有赋回 number，所以原值仍为 7。
    // 1. 基本类型复制数值，改变局部变量不影响实参。
    static int increment(int value) {
        return ++value;
    }

    // 传入 7 时，increment 拿到一份整数副本。
    // 传入数组时，change 拿到一份引用副本，两份引用最初指向同一个数组。
    // data[0]++ 顺着引用写进旧数组，所以调用者看到 8。
    // 随后 data 指向新建的 [99]，调用者没有重新赋值，仍指向旧数组。
    // 共享数组。alias 和 data 都指向含有 7 的数组。进入方法后多了一份引用。
    // 下标写入把数组改成 [8]。随后只有形参改指向 [99]。回到调用者看到 [8] 和 true。
    // 2. 复制引用后仍共享对象。最后的赋值只改变本方法的形参。
    static void change(int[] data) {
        if (data.length > 0) data[0]++;
        data = new int[]{99};
        System.out.println("  方法内重新指向 " + Arrays.toString(data));
    }

    // 隔离修改。接着复制当前的 [8]，再改副本的首元素。
    // 副本得到 [9]，原数组仍为 [8]，身份比较为 false。空数组则由长度判断保护，不访问不存在的下标。
    // 3. 为一维基本类型数组复制独立存储，原数组保持不动。
    static int[] changedCopy(int[] data) {
        int[] copy = data.clone();
        if (copy.length > 0) copy[0]++;
        return copy;
    }

    public static void main(String[] args) throws Exception {
        int number = 7;
        System.out.println("实验1 返回=" + increment(number) + " 原值=" + number);
        int[] data = {7};
        int[] alias = data;
        change(data);
        System.out.println("实验2 外部=" + Arrays.toString(data) + " 仍同一数组=" + (data == alias));
        int[] copy = changedCopy(data);
        System.out.println("实验3 副本=" + Arrays.toString(copy) + " 原值=" + data[0]
            + " 同一数组=" + (data == copy));
    }

    // 这些输出能验证对象身份和元素变化，不能推算内存地址、栈帧占用或实际分配次数。
    // 即时编译器可能在不改变可观察行为的前提下优化实现。
    // 还要注意，多维数组 clone 只复制外层，内部各行依旧可能共享。
    // 自测　给 change 加一个数组返回值。可先返回重新绑定的形参。
    // 验收时原数组为 [8]，返回数组为 [99]，两个引用不相同。
}
