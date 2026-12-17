package learn.c04.s02;

import java.nio.*;
import static learn.c04.s02.缓冲区读写.*;

// 04.02 / 03　根目录执行 sh 脚本/运行.sh 04 02 03。
// 本节的共用定义在 缓冲区读写.java。按住 Ctrl 或 ⌘ 点击用到的类型可以查看实现。
public class 示例03_保留未读字节 {
    public static void main(String[] args) {
        // 假设每条消息固定四字节。收到六字节后，读走第一条，剩下两个字节。
        // compact 把未读部分搬到开头，位置来到 2。再写入两个字节，flip 后就能读出完整第二条。
        // 测试中高两字节特意设为非零，以确认旧数据确实被保留。
        // 03 第一次只收到一条半消息。保留半条，再补齐另一半。
        ByteBuffer input = ByteBuffer.allocate(8);
        input.putInt(42).putShort((short) 0).flip();
        System.out.println("03 首条=" + input.getInt() + " " + state(input));
        // 此刻 position=4、limit=6。
        // 若用 clear，下一次 putShort 将从 0 开始，第二条消息的前两字节就不再计入有效区。
        input.compact();
        System.out.println("03 保留余量 " + state(input));
        input.putShort((short) 99).flip();
        System.out.println("03 次条=" + input.getInt() + " " + state(input));
    }
}
