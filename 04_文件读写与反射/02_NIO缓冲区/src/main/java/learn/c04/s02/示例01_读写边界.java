package learn.c04.s02;

import java.nio.*;
import static learn.c04.s02.缓冲区读写.*;

// 04.02 / 01　根目录执行 sh 脚本/运行.sh 04 02 01。
// 本节的共用定义在 缓冲区读写.java。按住 Ctrl 或 ⌘ 点击用到的类型可以查看实现。
public class 示例01_读写边界 {
    public static void main(String[] args) {
        // 容量 8，写入 42 后 position 来到 4。flip 只开放前四个字节，读完后剩余量为零。
        // clear 把 position 设为 0、limit 恢复为容量。
        // 用绝对下标读到旧值，说明 clear 没有擦除内存。
        // 01 写一个整数，观察读写边界的转换。
        ByteBuffer bytes = ByteBuffer.allocate(8);
        System.out.println("01 分配 " + state(bytes));
        bytes.putInt(42);
        System.out.println("01 写入 " + state(bytes));
        bytes.flip();
        System.out.println("01 翻转 " + state(bytes));
        System.out.println("01 取出=" + bytes.getInt() + " " + state(bytes));
        bytes.clear();
        System.out.println("01 清空游标 " + state(bytes) + " 原字节仍可见=" + bytes.getInt(0));
    }
}
